package de.jplag;

import java.io.File;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.ResourceBundle;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.jplag.clustering.ClusteringFactory;
import de.jplag.comparison.LongestCommonSubsequenceSearch;
import de.jplag.exceptions.ExitException;
import de.jplag.exceptions.RootDirectoryException;
import de.jplag.exceptions.SubmissionException;
import de.jplag.frequency.FrequencyAnalysis;
import de.jplag.merging.MatchMerging;
import de.jplag.options.JPlagOptions;
import de.jplag.options.SubmissionFileOptions;

/**
 * Main class for JPlag. Manages the whole source code plagiarism detection pipeline. Provides methods to run
 * comparisons on source code submissions, manage options, and log results. *
 * <p>
 * <b>Acknowledgments:</b> JPlag was originally created by Guido Malpohl and others (IPD Tichy) at Karlsruhe Institute
 * of Technology and revived by Timur Saglam and Sebastian Hahner. See <a href="https://jplag.de/">jplag.de</a> for more
 * information.
 * </p>
 */
public class JPlag {
    private static final Logger logger = LoggerFactory.getLogger(JPlag.class);

    /**
     * Version identifier of JPlag.
     */
    public static final Version JPLAG_VERSION = loadVersion();

    private static Version loadVersion() {
        ResourceBundle versionProperties = ResourceBundle.getBundle("de.jplag.version");
        String versionString = versionProperties.getString("version");
        Version currentVersion = Version.parseVersion(versionString);
        return currentVersion == null ? Version.DEVELOPMENT : currentVersion;
    }

    private final JPlagOptions options;

    /**
     * Creates and initializes a JPlag instance, parameterized by a set of options.
     * @param options determines the parameterization.
     * @deprecated in favor of static {@link #run(JPlagOptions)}.
     */
    @Deprecated(since = "4.3.0")
    public JPlag(JPlagOptions options) {
        this.options = options;
    }

    /**
     * Main procedure, executes the comparison of source code submissions.
     * @return the results of the comparison, specifically the submissions whose similarity exceeds a set threshold.
     * @throws ExitException if JPlag exits preemptively.
     * @deprecated in favor of static {@link #run(JPlagOptions)}.
     */
    @Deprecated(since = "4.3.0")
    public JPlagResult run() throws ExitException {
        return run(options);
    }

    /**
     * Main procedure, executes the comparison of source code submissions.
     * @param options determines the parameterization.
     * @return the results of the comparison, specifically the submissions whose similarity exceeds a set threshold.
     * @throws ExitException if JPlag exits preemptively.
     * @throws SubmissionException of not enough valid submissions are present.
     */
    public static JPlagResult run(JPlagOptions options) throws ExitException {
        checkForConfigurationConsistency(options);

        // Parse and validate submissions.
        SubmissionSetBuilder builder = new SubmissionSetBuilder(options.submissionFileOptions());
        SubmissionSet submissionSet = builder.buildSubmissionSet();
        submissionSet.parse(options.parsingOptions());

        LongestCommonSubsequenceSearch comparisonStrategy = new LongestCommonSubsequenceSearch(options);

        if (options.parsingOptions().normalize() && options.parsingOptions().language().supportsNormalization()
                && options.parsingOptions().language().requiresCoreNormalization()) {
            submissionSet.normalizeSubmissions();
        }
        int submissionCount = submissionSet.numberOfSubmissions();
        if (submissionCount < 2) {
            throw new SubmissionException("Not enough valid submissions! (found " + submissionCount + " valid submissions)");
        }

        // Compare valid submissions.
        JPlagResult result = comparisonStrategy.compareSubmissions(submissionSet);

        // Use Match Merging against obfuscation
        if (options.mergingOptions().enabled()) {
            result = new MatchMerging(options.mergingOptions(), options.parsingOptions()).mergeMatchesOf(result);
        }

        if (options.frequencyAnalysisOptions().enabled()) {
            result = FrequencyAnalysis.applyFrequencyWeighting(result, options.frequencyAnalysisOptions());
        }

        if (logger.isInfoEnabled()) {
            logger.info("Total time for comparing submissions: {}", TimeUtil.formatDuration(result.getComparisonDuration()));
        }
        result.setClusteringResult(ClusteringFactory.getClusterings(result.getAllComparisons(), options.clusteringConfiguration()));

        logSkippedSubmissions(submissionSet, options);

        return result;
    }

    private static void logSkippedSubmissions(SubmissionSet submissionSet, JPlagOptions options) {
        List<Submission> skippedSubmissions = submissionSet.getInvalidSubmissions();
        if (!skippedSubmissions.isEmpty()) {
            logger.warn("{} submissions were skipped (see errors above): {}", skippedSubmissions.size(), skippedSubmissions);
            if (options.parsingOptions().debugParser()) {
                logger.warn("Erroneous submissions were copied to {}", new File(JPlagOptions.ERROR_FOLDER).getAbsolutePath());
            }
        }
    }

    private static void checkForConfigurationConsistency(JPlagOptions options) throws RootDirectoryException {
        if (options.parsingOptions().normalize() && !options.parsingOptions().language().supportsNormalization()) {
            logger.error("The language module {} does not support normalization.", options.parsingOptions().language().getName());
        }

        List<String> duplicateNames = getDuplicateSubmissionFolderNames(options.submissionFileOptions());
        if (!duplicateNames.isEmpty()) {
            throw new RootDirectoryException(String.format("Duplicate root directory names found: %s", String.join(", ", duplicateNames)));
        }
    }

    private static List<String> getDuplicateSubmissionFolderNames(SubmissionFileOptions options) {
        List<String> duplicateNames = new ArrayList<>();
        Set<Path> alreadyFoundNames = new HashSet<>();
        for (Path file : options.submissionDirectories()) {
            if (!alreadyFoundNames.add(file.getFileName())) {
                duplicateNames.add(file.getFileName().toString());
            }
        }
        for (Path file : options.oldSubmissionDirectories()) {
            if (!alreadyFoundNames.add(file.getFileName())) {
                duplicateNames.add(file.getFileName().toString());
            }
        }
        return duplicateNames;
    }
}
