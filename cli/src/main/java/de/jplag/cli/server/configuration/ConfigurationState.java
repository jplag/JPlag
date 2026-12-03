package de.jplag.cli.server.configuration;

import de.jplag.JPlagResult;
import de.jplag.SubmissionSet;
import de.jplag.clustering.ClusteringFactory;
import de.jplag.clustering.ClusteringOptions;
import de.jplag.comparison.LongestCommonSubsequenceSearch;
import de.jplag.exceptions.ComparisonException;
import de.jplag.exceptions.SubmissionException;
import de.jplag.frequency.FrequencyAnalysis;
import de.jplag.frequency.FrequencyAnalysisOptions;
import de.jplag.merging.MatchMerging;
import de.jplag.merging.MergingOptions;
import de.jplag.options.JPlagOptions;
import de.jplag.options.ParsingOptions;
import de.jplag.options.ReportingOptions;
import de.jplag.options.SubmissionFileOptions;

/**
 * Temp
 */
public class ConfigurationState {
    /**
     * Temp
     */
    public SubmissionFileOptions submissionFileOptions;
    /**
     * Temp
     */
    public SubmissionSet submissionSet;
    /**
     * Temp
     */
    public ParsingOptions parsingOptions;
    /**
     * Temp
     */
    public ReportingOptions reportingOptions;
    /**
     * Temp
     */
    public ClusteringOptions clusteringOptions;
    /**
     * Temp
     */
    public MergingOptions mergingOptions;
    /**
     * Temp
     */
    public FrequencyAnalysisOptions frequencyAnalysisOptions;
    /**
     * Temp
     */
    public JPlagResult result;

    /**
     * Temp
     */
    public void runComparison() throws ComparisonException {
        LongestCommonSubsequenceSearch comparisonStrategy = new LongestCommonSubsequenceSearch(new JPlagOptions(
                submissionFileOptions, parsingOptions, new ReportingOptions(), clusteringOptions, mergingOptions, frequencyAnalysisOptions
        ));

        if (parsingOptions.normalize() && parsingOptions.language().supportsNormalization()
                && parsingOptions.language().requiresCoreNormalization()) {
            submissionSet.normalizeSubmissions();
        }

        // Compare valid submissions.
        result = comparisonStrategy.compareSubmissions(submissionSet);

        // Use Match Merging against obfuscation
        if (mergingOptions.enabled()) {
            result = new MatchMerging(mergingOptions, parsingOptions).mergeMatchesOf(result);
        }

        if (frequencyAnalysisOptions.enabled()) {
            result = FrequencyAnalysis.applyFrequencyWeighting(result, frequencyAnalysisOptions);
        }

        result.setClusteringResult(ClusteringFactory.getClusterings(result.getAllComparisons(), clusteringOptions));

    }
}
