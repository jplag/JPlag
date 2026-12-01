package de.jplag.cli;

import java.io.File;
import java.io.IOException;
import java.nio.file.FileSystem;
import java.nio.file.FileSystems;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Collection;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;
import java.util.stream.Stream;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.jplag.cli.options.CliOptions;
import de.jplag.cli.picocli.CliInputHandler;
import de.jplag.clustering.ClusteringOptions;
import de.jplag.clustering.Preprocessing;
import de.jplag.frequency.FrequencyAnalysisOptions;
import de.jplag.frequency.MatchWeightingFunction;
import de.jplag.frequency.strategy.FrequencyAnalysisStrategy;
import de.jplag.merging.MergingOptions;
import de.jplag.options.JPlagOptions;
import de.jplag.options.ParsingOptions;
import de.jplag.options.ReportingOptions;
import de.jplag.options.SubmissionFileOptions;

/**
 * Handles the building of JPlag options from the cli options.
 */
public class JPlagOptionsBuilder {
    private static final Logger logger = LoggerFactory.getLogger(JPlagOptionsBuilder.class);
    private static final String ERROR_OPEN_ZIP = "Cannot open zip file as submission directory: %s";

    private final CliInputHandler cliInputHandler;
    private final CliOptions cliOptions;

    private final Consumer<AutoCloseable> registerCloseable;

    /**
     * @param cliInputHandler The cli handler containing the parsed cli options.
     * @param registerCloseable A consumer for closeables that have to be handled after the cli run
     */
    public JPlagOptionsBuilder(CliInputHandler cliInputHandler, Consumer<AutoCloseable> registerCloseable) {
        this.cliInputHandler = cliInputHandler;
        this.cliOptions = this.cliInputHandler.getCliOptions();
        this.registerCloseable = registerCloseable;
    }

    /**
     * Builds the JPlag options.
     * @return The JPlag options.
     * @throws CliException If the input handler could properly parse everything.
     */
    public JPlagOptions buildOptions() throws CliException {
        return new JPlagOptions(getSubmissionFileOptions(), getParsingOptions(), getReportingOptions(), getClusteringOptions(), getMergingOptions(),
                getFrequencyAnalysisOptions());
    }

    private SubmissionFileOptions getSubmissionFileOptions() {
        Set<File> submissionDirectories = new HashSet<>(List.of(this.cliOptions.rootDirectory));
        Set<File> oldSubmissionDirectories = Set.of(this.cliOptions.oldDirectories);
        submissionDirectories.addAll(List.of(this.cliOptions.newDirectories));
        String baseCodePath = this.cliOptions.baseCode;
        Path baseCodeDirectory = baseCodePath == null ? null : Path.of(baseCodePath);
        return new SubmissionFileOptions(mapCliSubmissionDirectoriesToPaths(submissionDirectories),
                mapCliSubmissionDirectoriesToPaths(oldSubmissionDirectories), baseCodeDirectory, this.cliOptions.advanced.subdirectory,
                this.cliOptions.advanced.exclusionFileName);
    }

    private ParsingOptions getParsingOptions() throws CliException {
        List<String> suffixes = List.of(this.cliOptions.advanced.suffixes);
        return new ParsingOptions(this.cliInputHandler.getSelectedLanguage(), this.cliOptions.minTokenMatch, suffixes, this.cliOptions.advanced.debug,
                this.cliOptions.normalize, this.cliOptions.advanced.analyzeComments, ParsingOptions.DEFAULT_SIMILARITY_METRIC,
                this.cliOptions.advanced.similarityThreshold);
    }

    private Set<Path> mapCliSubmissionDirectoriesToPaths(Collection<File> submissionDirectory) throws CliException {
        Set<Path> result = new HashSet<>();
        for (File dir : submissionDirectory) {
            if (dir.isFile() && dir.getName().endsWith(".zip")) {
                try {
                    FileSystem fileSystem = FileSystems.newFileSystem(dir.toPath());
                    registerCloseable.accept(fileSystem);
                    Path root = fileSystem.getRootDirectories().iterator().next();
                    try (Stream<Path> childStream = Files.list(root)) {
                        List<Path> children = childStream.toList();
                        if (children.size() == 1 && Files.isDirectory(children.getFirst())) {
                            root = children.getFirst();
                        }
                        result.add(root);
                    }
                } catch (IOException _) {
                    throw new CliException(String.format(ERROR_OPEN_ZIP, dir.getAbsolutePath()));
                }
            } else {
                result.add(dir.toPath());
            }
        }
        return result;
    }

    private ReportingOptions getReportingOptions() {
        return new ReportingOptions(this.cliOptions.shownComparisons);
    }

    private Set<Path> mapCliSubmissionDirectoriesToPaths(Collection<File> submissionDirectory) {
        return submissionDirectory.stream().map(File::toPath).collect(Collectors.toSet());
    }

    private ClusteringOptions getClusteringOptions() {
        Preprocessing preprocessor = ClusteringOptions.DEFAULT_PREPROCESSOR;
        double preprocessorPercentile = ClusteringOptions.DEFAULT_PREPROCESSOR_PERCENTILE;
        double preprocessorThreshold = ClusteringOptions.DEFAULT_PREPROCESSOR_THRESHOLD;
        if (this.cliOptions.clusterPreprocessingNone) {
            preprocessor = Preprocessing.NONE;
        }

        if (this.cliOptions.clusterPreprocessingCdf) {
            preprocessor = Preprocessing.CUMULATIVE_DISTRIBUTION_FUNCTION;
        }

        if (this.cliOptions.clusterPreprocessingPercentile != 0) {
            preprocessor = Preprocessing.PERCENTILE;
            preprocessorPercentile = this.cliOptions.clusterPreprocessingPercentile;
        }

        if (this.cliOptions.clusterPreprocessingThreshold != 0) {
            preprocessor = Preprocessing.THRESHOLD;
            preprocessorThreshold = this.cliOptions.clusterPreprocessingThreshold;
        }

        return new ClusteringOptions(this.cliOptions.clustering.enabled.metric, this.cliOptions.clusterSpectralBandwidth,
                this.cliOptions.clusterSpectralNoise, this.cliOptions.clusterSpectralMinRuns, this.cliOptions.clusterSpectralMaxRuns,
                this.cliOptions.clusterSpectralKMeansIterations, this.cliOptions.clusterAgglomerativeThreshold, preprocessor,
                !this.cliOptions.clustering.disable, this.cliOptions.clustering.enabled.algorithm,
                this.cliOptions.clusterAgglomerativeInterClusterSimilarity, preprocessorThreshold, preprocessorPercentile);
    }

    private MergingOptions getMergingOptions() {
        return new MergingOptions(this.cliOptions.merging.enabled, this.cliOptions.merging.minimumNeighborLength,
                this.cliOptions.merging.maximumGapSize, this.cliOptions.merging.minimumRequiredMerges);
    }

    private FrequencyAnalysisOptions getFrequencyAnalysisOptions() {
        CliOptions.FrequencyAnalysis frequencyOptions = this.cliOptions.highlightExtraction;
        FrequencyAnalysisStrategy frequencyStrategy = frequencyOptions.frequencyStrategy.create(frequencyOptions.minimumSubsequenceLength);
        MatchWeightingFunction weightingFunction = frequencyOptions.weightingFunction.create();
        return new FrequencyAnalysisOptions(frequencyOptions.enabled, frequencyStrategy, frequencyOptions.minimumSubsequenceLength, weightingFunction,
                frequencyOptions.weightingFactor);
    }
}
