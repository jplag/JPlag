package de.jplag.cli.server.configuration.configurationDTO;

/**
 * Response for the language endpoint
 * @param validSubmissions number of valid submissions
 * @param invalidSubmissions number of invalid submissions
 * @param avgTokens average tokens per submission
 * @param maxTokens maximum number of tokens found in a submission
 */
public record LanguageResponse(int validSubmissions, int invalidSubmissions, double avgTokens, int maxTokens) {
}
