package de.jplag.cli.server.configuration.handlers;

import de.jplag.cli.server.ResponseData;
import de.jplag.cli.server.configuration.ConfigurationState;
import de.jplag.cli.server.configuration.configurationDTO.ComparisonData;
import de.jplag.clustering.ClusteringOptions;
import de.jplag.exceptions.ComparisonException;
import de.jplag.merging.MergingOptions;

/**
 * Handles the configuration ui endpoint for specifying comparison options
 */
public class ComparisonHandler extends RoutingHandler<ComparisonData, Object> {

    /**
     * Creates a new ComparisonHandler
     * @param state Shared state object of the configuration process
     */
    public ComparisonHandler(ConfigurationState state) {
        super(state);
    }

    @Override
    protected ResponseData handle(ComparisonData data) {
        state.mergingOptions = new MergingOptions(data.merging());
        state.clusteringOptions = new ClusteringOptions(data.clustering());
        try {
            state.runComparison();

        } catch (ComparisonException e) {
            return buildErrorResponse("Error during comparison: " + e.getMessage());
        }
        return buildResponse(null);
    }
}

