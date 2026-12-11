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

import de.jplag.cli.options.CliOptions;
import de.jplag.cli.picocli.CliInputHandler;
import de.jplag.frequency.FrequencyAnalysisOptions;
import de.jplag.frequency.MatchWeightingFunction;
import de.jplag.frequency.strategy.FrequencyAnalysisStrategy;
import de.jplag.merging.MergingOptions;
import de.jplag.options.ClusteringAlgorithm;
import de.jplag.options.ClusteringConfiguration;
import de.jplag.options.ClusteringPreprocessing;
import de.jplag.options.JPlagOptions;
import de.jplag.options.ParsingOptions;
import de.jplag.options.ReportingOptions;
import de.jplag.options.SubmissionFileOptions;

/**
 * Handles the building of JPlag options from the cli options.
 */
public class JPlagOptionsBuilder {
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

    private SubmissionFileOptions getSubmissionFileOptions() throws CliException {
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

    private ClusteringConfiguration getClusteringOptions() {
        if (cliOptions.clustering.disable) {
            return new ClusteringConfiguration.Disabled();
        }

        ClusteringPreprocessing preprocessing = getClusterPreprocessing();

        ClusteringAlgorithm algorithm = ClusteringConfiguration.DEFAULT.algorithm();

        if (cliOptions.clustering.enabled.algorithm == ClusteringAlgorithm.Spectral.class) {
            algorithm = new ClusteringAlgorithm.Spectral(cliOptions.clusterSpectralBandwidth, cliOptions.clusterSpectralNoise,
                    cliOptions.clusterSpectralMinRuns, cliOptions.clusterSpectralMaxRuns, cliOptions.clusterSpectralKMeansIterations);
        } else if (cliOptions.clustering.enabled.algorithm == ClusteringAlgorithm.Agglomerative.class) {
            algorithm = new ClusteringAlgorithm.Agglomerative(cliOptions.clusterAgglomerativeThreshold,
                    cliOptions.clusterAgglomerativeInterClusterSimilarity);
        }

        return new ClusteringConfiguration.Enabled(cliOptions.clustering.enabled.metric, algorithm, preprocessing);
    }

    private ClusteringPreprocessing getClusterPreprocessing() {
        ClusteringPreprocessing preprocessing = ClusteringConfiguration.DEFAULT.preprocessing();

        if (this.cliOptions.clusterPreprocessingNone) {
            preprocessing = new ClusteringPreprocessing.None();
        }

        if (this.cliOptions.clusterPreprocessingCdf) {
            preprocessing = new ClusteringPreprocessing.Cdf();
        }

        if (this.cliOptions.clusterPreprocessingPercentile != 0) {
            preprocessing = new ClusteringPreprocessing.Percentile(cliOptions.clusterPreprocessingPercentile);
        }

        if (this.cliOptions.clusterPreprocessingThreshold != 0) {
            preprocessing = new ClusteringPreprocessing.Threshold(cliOptions.clusterPreprocessingThreshold);
        }
        return preprocessing;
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
