package de.jplag.cli.server.configuration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.sun.net.httpserver.HttpExchange;
import de.jplag.Language;
import de.jplag.LanguageLoader;
import de.jplag.Submission;
import de.jplag.SubmissionSet;
import de.jplag.SubmissionSetBuilder;
import de.jplag.cli.server.HttpRequestMethod;
import de.jplag.cli.server.RoutingAlias;
import de.jplag.cli.server.RoutingResources;
import de.jplag.cli.server.WebServer;
import de.jplag.cli.server.configuration.configurationDTO.LanguageData;
import de.jplag.cli.server.configuration.configurationDTO.LanguageResponse;
import de.jplag.cli.server.configuration.configurationDTO.SubmissionData;
import de.jplag.cli.server.configuration.configurationDTO.SubmissionResponse;
import de.jplag.cli.server.configuration.handlers.LanguageHandler;
import de.jplag.cli.server.configuration.handlers.SubmissionFilesHandler;
import de.jplag.exceptions.ExitException;
import de.jplag.multilang.MultiLanguage;
import de.jplag.multilang.MultiLanguageOptions;
import de.jplag.options.ParsingOptions;
import de.jplag.options.SubmissionFileOptions;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * A webserver that handles interactions with the web-based configuration ui
 */
public class ConfigurationSever extends WebServer {
    private static final String UI_RESOURCE_PREFIX = "configuration-ui";
    private static final String INDEX_PATH = "index.html";
    private static final String RESULT_PATH = "results.jplag";

    /**
     * Launches a locally hosted configuration ui.
     * @param port The port to use for the server. You can use 0 to use any free port.
     * @throws IOException If the result file cannot be read
     */
    public ConfigurationSever(int port) throws IOException {
        super(port);
        ConfigurationState state = new ConfigurationState();

        this.routingTree.insertRouting("submissions", new SubmissionFilesHandler(state));
        this.routingTree.insertRouting("languages", new LanguageHandler(state));

        this.routingTree.insertRouting("", new RoutingResources(UI_RESOURCE_PREFIX).or(new RoutingAlias(INDEX_PATH)));
    }
/*
    @Override
    public void handle(HttpExchange exchange) throws IOException {
        HttpRequestMethod method = HttpRequestMethod.fromName(exchange.getRequestMethod());
            Object response = null;
            String path = exchange.getRequestURI().getPath();
            if (path.endsWith("submissions")) {
                handleSubmissions(exchange);
            }
            if (path.endsWith("languages")) {
                handleLanguages(exchange);
                exchange.close();
                return;

            }
            if (path.endsWith("comparisonOptions")) {
                exchange.close();
                return;

            }
            if (path.endsWith("reportFileOptions")) {
                exchange.close();
                return;
            }
            if (response != null) {
                exchange.sendResponseHeaders(200, 0);
                exchange.getResponseBody().write(objectMapper.writeValueAsString(response).getBytes());
                exchange.close();
                return;
            }
        }
        super.handle(exchange);
    }*/


}
