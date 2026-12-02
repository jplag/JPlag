package de.jplag.cli.server.configuration.configurationDTO;

import java.util.Map;

public record SubmissionResponse(int newSubmissions, int oldSubmissions, Map<String, Integer> detectedLanguages) {
}
