package de.jplag.cli.server.configuration.configurationDTO;

import java.util.Map;

/**
 * Response data for the submission endpoint
 * @param newSubmissions number of submissions in new folders
 * @param oldSubmissions number of submissions in old folders
 * @param detectedLanguages map from detected languages to the number of appearances they have
 */
public record SubmissionResponse(int newSubmissions, int oldSubmissions, Map<String, Integer> detectedLanguages) {
}
