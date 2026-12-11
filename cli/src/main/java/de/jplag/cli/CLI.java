package de.jplag.cli;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import de.jplag.JPlag;
import de.jplag.JPlagComparison;
import de.jplag.JPlagResult;
import de.jplag.LanguageLoader;
import de.jplag.cli.logger.CliProgressBarProvider;
import de.jplag.cli.logger.CollectedLogger;
import de.jplag.cli.logger.CollectedLoggerFactory;
import de.jplag.cli.picocli.CliInputHandler;
import de.jplag.exceptions.ExitException;
import de.jplag.logging.ProgressBarLogger;
import de.jplag.options.JPlagOptions;
import de.jplag.pdf.PdfPrinter;
import de.jplag.util.FileUtils;

/**
 * Command line interface class, allows using via command line.
 * @see CLI#main(String[])
 */
public final class CLI {
    private static final Logger logger = LoggerFactory.getLogger(CLI.class);

    private static final String DEFAULT_FILE_EXTENSION = ".jplag";
    private static final int NAME_COLLISION_ATTEMPTS = 4;

    private static final String OUTPUT_FILE_EXISTS = "The output file already exists. You can use --overwrite to overwrite the file.";
    private static final String OUTPUT_FILE_NOT_WRITABLE = "The output file (%s) cannot be written to.";

    private static final String ZIP_FILE_EXTENSION = ".zip";

    private static final String JPLAG_MODULES_KEY = "JPLAG_MODULES";

    private final CliInputHandler inputHandler;

    private final List<AutoCloseable> toCloseAfterRun;

    /**
     * Creates a cli.
     * @param args The command line arguments
     */
    public CLI(String[] args) {
        this.inputHandler = new CliInputHandler(args);
        this.toCloseAfterRun = new ArrayList<>();
    }

    /**
     * Executes the cli.
     * @throws ExitException If anything on the side of JPlag goes wrong
     * @throws IOException If any files did not work
     */
    public void executeCli() throws ExitException, IOException {
        logger.debug("Your version of JPlag is {}", JPlag.JPLAG_VERSION);

        boolean shouldAbortRunNow = this.inputHandler.parse();

        // check version regardless of parsing result
        if (!this.inputHandler.getCliOptions().advanced.skipVersionCheck) {
            JPlagVersionChecker.printVersionNotification();
        }

        if (shouldAbortRunNow) {
            // help text has been printed, do nothing else
            return;
        }

        CollectedLogger.setLogLevel(this.inputHandler.getCliOptions().advanced.logLevel);
        ProgressBarLogger.setProgressBarProvider(new CliProgressBarProvider());
        if (this.inputHandler.getCliOptions().advanced.submissionCharsetOverride != null) {
            FileUtils.setOverrideSubmissionCharset(this.inputHandler.getCliOptions().advanced.submissionCharsetOverride);
        }

        switch (this.inputHandler.getCliOptions().mode) {
            case RUN -> runJPlag();
            case VIEW -> runViewer(this.inputHandler.getFileForViewMode());
            case RUN_AND_VIEW -> runAndView();
            case AUTO -> selectModeAutomatically();
        }

    }

    /**
     * Executes the cli and handles the exceptions that might occur.
     * @return true, if an exception has been caught.
     */
    public boolean executeCliAndHandleErrors() {
        boolean hadErrors = false;

        try {
            this.executeCli();
        } catch (IOException | ExitException exception) {
            if (exception.getCause() != null) {
                logger.error("{} - {}", exception.getMessage(), exception.getCause().getMessage());
            } else {
                logger.error(exception.getMessage());
            }
            hadErrors = true;
        } finally {
            toCloseAfterRun.forEach(it -> {
                try {
                    it.close();
                } catch (Exception _) {
                    // ignore. If closing fails at this point there is nothing we can do
                }
            });
            finalizeLogger();
        }

        return hadErrors;
    }

    /**
     * Runs JPlag and returns the file the result has been written to.
     * @return The file containing the result
     * @throws ExitException If JPlag threw an exception
     * @throws IOException If the file could not be written
     */
    public Path runJPlag() throws ExitException, IOException {
        Path target = Path.of(getWritableFileName()).toAbsolutePath();

        JPlagOptionsBuilder optionsBuilder = new JPlagOptionsBuilder(this.inputHandler, toCloseAfterRun::add);
        JPlagOptions options = optionsBuilder.buildOptions();
        JPlagResult result = JPlagRunner.runJPlag(options);

        try {
            this.printPdfForTesting(result);
        } catch (IOException e) {
            throw new RuntimeException(e);
        }

        OutputFileGenerator.generateJPlagResultFile(result, target);
        OutputFileGenerator.generateCsvOutput(result, Path.of(getResultFileBaseName()), this.inputHandler.getCliOptions());

        return target;
    }

    private void printPdfForTesting(JPlagResult result) throws IOException, CliException {
        File directory = new File(new File(getWritableFileName()).getAbsoluteFile().getParentFile(), "pdfs");

        directory.mkdirs();

        PdfPrinter printer = new PdfPrinter(result, new File(directory, "overview.pdf"));
        printer.printTitle("Overview");
        printer.printOverview();
        printer.save();

        for (JPlagComparison comparison : result.getComparisons(10)) {
            PdfPrinter comparisonPrinter = new PdfPrinter(result,
                    new File(directory, "comparison_" + comparison.firstSubmission() + "-" + comparison.secondSubmission() + ".pdf"));
            comparisonPrinter.printTitle("Comparison: \n" + comparison.firstSubmission() + "\n" + comparison.secondSubmission());
            comparisonPrinter.printComparison(comparison);
            comparisonPrinter.save();
        }
    }

    /**
     * Runs JPlag and shows the result in the report viewer.
     * @throws IOException If something went wrong with the internal server.
     * @throws ExitException If JPlag threw an exception.
     */
    public void runAndView() throws IOException, ExitException {
        runViewer(runJPlag());
    }

    /**
     * Runs the report viewer using the given file as the default result.jplag.
     * @param resultFile is the result file to pass to the viewer. Can be null, if no result should be opened by default
     * @throws IOException If something went wrong with the internal server
     */
    public void runViewer(Path resultFile) throws IOException {
        finalizeLogger(); // Prints the errors. The later finalizeLogger will print any errors logged after this point.
        JPlagRunner.runInternalServer(resultFile, this.inputHandler.getCliOptions().advanced.port, this.inputHandler.getCliOptions().advanced.host);
    }

    private void selectModeAutomatically() throws IOException, ExitException {
        List<Path> inputs = this.getAllInputs();

        if (inputs.isEmpty()) {
            this.runViewer(null);
            return;
        }

        // if the selected mode is auto and there is exactly one result file specified it is opened in the report viewer
        if (inputs.size() == 1 && (inputs.getFirst().getFileSystem().toString().endsWith(ZIP_FILE_EXTENSION)
                || inputs.getFirst().getFileName().endsWith(DEFAULT_FILE_EXTENSION))) {
            this.runViewer(inputs.getFirst());
            return;
        }

        this.runAndView();
    }

    private List<Path> getAllInputs() {
        List<File> inputs = new ArrayList<>();
        inputs.addAll(List.of(this.inputHandler.getCliOptions().rootDirectory));
        inputs.addAll(List.of(this.inputHandler.getCliOptions().newDirectories));
        inputs.addAll(List.of(this.inputHandler.getCliOptions().oldDirectories));
        return inputs.stream().map(File::toPath).toList();
    }

    private void finalizeLogger() {
        ILoggerFactory factory = LoggerFactory.getILoggerFactory();
        if (!(factory instanceof CollectedLoggerFactory collectedLoggerFactory)) {
            return;
        }
        collectedLoggerFactory.finalizeInstances();
    }

    private String getResultFilePath() {
        String optionValue = this.inputHandler.getCliOptions().resultFile;
        if (optionValue.endsWith(DEFAULT_FILE_EXTENSION)) {
            return optionValue;
        }
        if (optionValue.endsWith(ZIP_FILE_EXTENSION)) {
            int endIndex = optionValue.length() - ZIP_FILE_EXTENSION.length();
            return optionValue.substring(0, endIndex) + DEFAULT_FILE_EXTENSION;
        }
        return optionValue + DEFAULT_FILE_EXTENSION;
    }

    private String getResultFileBaseName() {
        String defaultOutputFile = getResultFilePath();
        return defaultOutputFile.substring(0, defaultOutputFile.length() - DEFAULT_FILE_EXTENSION.length());
    }

    private String getOffsetFileName(int offset) {
        if (offset <= 0) {
            return getResultFilePath();
        }
        return getResultFileBaseName() + "(" + offset + ")" + DEFAULT_FILE_EXTENSION;
    }

    private String getWritableFileName() throws CliException {
        int retryAttempt = 0;
        while (!this.inputHandler.getCliOptions().advanced.overwrite && new File(getOffsetFileName(retryAttempt)).exists()
                && retryAttempt < NAME_COLLISION_ATTEMPTS) {
            retryAttempt++;
        }

        String targetFileName = this.getOffsetFileName(retryAttempt);
        File targetFile = new File(targetFileName);
        if (!this.inputHandler.getCliOptions().advanced.overwrite && targetFile.exists()) {
            throw new CliException(OUTPUT_FILE_EXISTS);
        }

        if (!FileUtils.checkWritable(targetFile)) {
            throw new CliException(String.format(OUTPUT_FILE_NOT_WRITABLE, targetFileName));
        }

        return targetFileName;
    }

    /**
     * Entry point for the JPlag CLI application. Initializes the CLI and handles execution and errors.
     * @param args command-line arguments passed to the application
     */
    public static void main(String[] args) {
        // This needs to be executed before any other code, as it changes the default behavior of the JVM for network
        // connections.
        System.setProperty("java.net.preferIPv4Stack", "true");

        if (System.getenv().containsKey(JPLAG_MODULES_KEY)) {
            LanguageLoader.loadModulesFromPath(System.getenv().get(JPLAG_MODULES_KEY));
        }

        CLI cli = new CLI(args);
        if (cli.executeCliAndHandleErrors()) {
            System.exit(1);
        }
    }
}
