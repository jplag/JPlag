package de.jplag.cli.server.configuration.handlers;

import de.jplag.cli.server.configuration.ConfigurationState;
import de.jplag.cli.server.configuration.configurationDTO.ReportFileData;

public class ReportingHandler extends RoutingHandler<ReportFileData, Object> {


    public ReportingHandler(ConfigurationState state) {
        super(state);
    }

    @Override
    protected Object handle(ReportFileData data) {

        return new Object() {};
    }

    @Override
    protected String getHandleErrorMessage() {
        return "";
    }
}
