package de.jplag.cli.server.configuration.handlers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JavaType;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import de.jplag.cli.server.ContentType;
import de.jplag.cli.server.HttpRequestMethod;
import de.jplag.cli.server.ResponseData;
import de.jplag.cli.server.Routing;
import de.jplag.cli.server.RoutingPath;
import de.jplag.cli.server.WebServer;
import de.jplag.cli.server.configuration.ConfigurationState;
import de.jplag.cli.server.configuration.configurationDTO.SubmissionData;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;

abstract class RoutingHandler<I, O> implements Routing {

    private final ObjectMapper objectMapper = new ObjectMapper();
    private final JavaType inputType;
    protected final ConfigurationState state;
    protected static final int BAD_REQUEST_CODE = 400;
    protected static final int INTERNAL_SERVER_ERROR_CODE = 500;

    public RoutingHandler(ConfigurationState state) {
        this.state = state;
        this.inputType = objectMapper.getTypeFactory()
                .findTypeParameters(getClass(), RoutingHandler.class)[0];
    }


    @Override
    public HttpRequestMethod[] allowedMethods() {
        return new HttpRequestMethod[] {HttpRequestMethod.POST};
    }

    @Override
    public ResponseData fetchData(RoutingPath subPath, HttpExchange request, WebServer viewer) {
        I data;
        var a = SubmissionData.class;
        try {
            data = objectMapper.readValue(request.getRequestBody(), inputType);
        } catch (IOException e) {
            return buildErrorResponse(BAD_REQUEST_CODE, "Could not parse request body");
        }
        return handle(data);
    }

    protected abstract ResponseData handle(I data);


    private ResponseData buildErrorResponse(int code, String message) {
        return new ResponseData(new ByteArrayInputStream(message.getBytes(StandardCharsets.UTF_8)), ContentType.PLAIN, 0, code);
    }

    protected ResponseData buildErrorResponse(String message) {
        return buildErrorResponse(BAD_REQUEST_CODE, message);
    }

    protected ResponseData buildResponse(O result) {
        try {
            return new ResponseData(new ByteArrayInputStream(objectMapper.writeValueAsBytes(result)));
        } catch (JsonProcessingException e) {
            return buildErrorResponse(INTERNAL_SERVER_ERROR_CODE, "Error building response");
        }
    }
}
