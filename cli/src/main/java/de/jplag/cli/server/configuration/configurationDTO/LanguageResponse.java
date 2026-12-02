package de.jplag.cli.server.configuration.configurationDTO;

public record LanguageResponse(int validSubmissions, int invalidSubmissions, double avgTokens, int maxTokens) {
}
