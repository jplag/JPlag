package de.jplag.cli.server.configuration.configurationDTO;

/**
 * Input data from the language end points
 * @param identifier identifier of the language
 * @param minimumTokenMatch MMT to use for this language
 */
public record LanguageData (String identifier, int minimumTokenMatch) {

}
