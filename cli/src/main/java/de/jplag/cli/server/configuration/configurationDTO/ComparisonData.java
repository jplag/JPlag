package de.jplag.cli.server.configuration.configurationDTO;

/**
 * Input data for the comparison end point
 * @param clustering whether clustering is enabled
 * @param merging whether match merging is enabled
 */
public record ComparisonData(boolean clustering, boolean merging) {
}
