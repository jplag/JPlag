package de.jplag.cli.server.configuration.configurationDTO;

import java.util.List;

/**
 * Input data of the submission end point
 * @param newSubmissions Paths to new submissions
 * @param oldSubmissions Paths to old submissions
 * @param baseCode Path to the basecode
 */
public record SubmissionData(List<String> newSubmissions, List<String> oldSubmissions, String baseCode) {
}
