package de.jplag.cli.picocli;

import static picocli.CommandLine.Model.UsageMessageSpec.SECTION_KEY_COMMAND_LIST_HEADING;
import static picocli.CommandLine.Model.UsageMessageSpec.SECTION_KEY_DESCRIPTION_HEADING;
import static picocli.CommandLine.Model.UsageMessageSpec.SECTION_KEY_OPTION_LIST;
import static picocli.CommandLine.Model.UsageMessageSpec.SECTION_KEY_SYNOPSIS;

import java.io.File;
import java.nio.file.Path;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

import de.jplag.JPlag;
import de.jplag.Language;
import de.jplag.LanguageLoader;
import de.jplag.cli.CliException;
import de.jplag.cli.options.CliOptions;
import de.jplag.cli.options.DefaultProvider;
import de.jplag.options.LanguageOption;
import de.jplag.options.LanguageOptions;

import picocli.CommandLine;
import picocli.CommandLine.ParseResult;

/**
 * Handles the parsing of the command line arguments.
 */
public class CliInputHandler {
    private static final String OPTION_LIST_HEADING = "Parameter descriptions: ";

    private static final String AMBIGUOUS_VIEW_FILE = "There are multiple files specified for '--mode VIEW', please make sure only to specify one.";
    private static final String UNKNOWN_LANGUAGE_EXCEPTION = "Language %s does not exists. Available languages are: %s";
    private static final String IMPOSSIBLE_EXCEPTION = "This should not have happened."
            + " Please create an issue on github (https://github.com/jplag/JPlag/issues) with the entire output.";

    private static final String[] DESCRIPTIONS = {"Detecting Software Plagiarism", "Software-Archaeological Playground", "Since 1996",
            "Scientifically Published", "Maintained by SDQ", "RIP Structure and Table", "What else?", "You have been warned!", "Since Java 1.0",
            "More Abstract than Tree", "Students Nightmare", "No, changing variable names does not work...", "The tech is out there!",
            "Developed by Plagiarism Experts.", "State of the Art Obfuscation Resilience", "helmholtz.software/software/jplag", "jplag.de",
            "Created by Guido Malpohl and others", "Revived by Timur Saglam and Sebastian Hahner", "Created at KIT"};
    private static final String DESCRIPTION_PATTERN = "%nJPlag - %s%n%s%n%n";
    private static final String CREDITS = "Created by IPD Tichy, Guido Malpohl, and others. Revived by Timur Saglam and Sebastian Hahner. Maintained by Robin Maisch and Nils Niehues.";

    private static final String PARAMETER_SHORT_PREFIX = "  -";
    private static final String PARAMETER_SHORT_ADDITIONAL_INDENT = "    ";

    private static final char RESULT_FILE_OPTION_NAME = 'r';

    private static final Random RANDOM = new SecureRandom();

    private final String[] args;
    private final CliOptions options;
    private final CommandLine commandLine;

    private ParseResult parseResult;

    /**
     * Creates a new handler. Before using it you need to call {@link #parse()}.
     * @param args The arguments.
     */
    public CliInputHandler(String[] args) {
        this.args = args;
        this.options = new CliOptions();
        this.commandLine = buildCommandLine();
    }

    private CommandLine buildCommandLine() {
        CommandLine cli = new CommandLine(this.options).setCaseInsensitiveEnumValuesAllowed(true);
        cli.setHelpFactory(new HelpFactory());

        cli.getHelpSectionMap().put(SECTION_KEY_OPTION_LIST, help -> help.optionList().lines().map(it -> {
            if (it.startsWith(PARAMETER_SHORT_PREFIX)) {
                return PARAMETER_SHORT_ADDITIONAL_INDENT + it;
            }
            return it;
        }).collect(Collectors.joining(System.lineSeparator())) + System.lineSeparator());
        cli.getHelpSectionMap().put(SECTION_KEY_COMMAND_LIST_HEADING, _ -> "Languages:" + System.lineSeparator());

        for (CommandLine.Model.CommandSpec subcommand : buildSubcommands()) {
            cli.addSubcommand(subcommand).setHelpFactory(new HelpFactory());
        }

        cli.getCommandSpec().version("JPlag version " + JPlag.JPLAG_VERSION.toString());
        cli.getHelpSectionMap().put(SECTION_KEY_SYNOPSIS, help -> help.synopsis(help.synopsisHeadingLength()) + generateDescription());
        cli.getHelpSectionMap().put(SECTION_KEY_DESCRIPTION_HEADING, _ -> OPTION_LIST_HEADING);
        cli.setAllowSubcommandsAsOptionParameters(true);
        cli.setDefaultValueProvider(new DefaultProvider());

        return cli;
    }

    private List<CommandLine.Model.CommandSpec> buildSubcommands() {
        return LanguageLoader.getAllAvailableLanguages().values().stream().map(language -> {
            CommandLine.Model.CommandSpec command = CommandLine.Model.CommandSpec.create().name(language.getIdentifier());

            for (LanguageOption<?> option : language.getOptions().getOptionsAsList()) {
                command.addOption(CommandLine.Model.OptionSpec.builder(option.getNameAsUnixParameter()).type(option.getType().getJavaType())
                        .description(option.getDescription()).build());
            }
            command.version(language.getVersionFlagInformation());
            command.addMixin("root", buildRootParametersForSubcommands());

            return command;
        }).toList();
    }

    private CommandLine.Model.CommandSpec buildRootParametersForSubcommands() {
        CommandLine.Model.CommandSpec originalOptions = CommandLine.Model.CommandSpec.forAnnotatedObject(this.options);
        CommandLine.Model.CommandSpec hiddenOptions = CommandLine.Model.CommandSpec.create();
        for (CommandLine.Model.OptionSpec option : originalOptions.options()) {
            hiddenOptions.addOption(CommandLine.Model.OptionSpec.builder(option).hidden(true).required(false).build());
        }
        for (CommandLine.Model.PositionalParamSpec parameter : originalOptions.positionalParameters()) {
            hiddenOptions.addPositional(CommandLine.Model.PositionalParamSpec.builder(parameter).hidden(true).required(false).build());
        }
        return hiddenOptions;
    }

    /**
     * Parses the cli parameters and prints the usage help if requested.
     * @return true, if the usage help has been requested. In this case the program should stop.
     * @throws CliException If something went wrong during parsing.
     */
    public boolean parse() throws CliException {
        try {
            this.parseResult = this.commandLine.parseArgs(args);
            HelpType helpType = getRequestedHelpType();
            if (helpType == HelpType.NONE) {
                return false;
            }

            CommandLine helpTarget = getCommandRequestingHelp();

            if (helpType == HelpType.USAGE) {
                helpTarget.usage(commandLine.getOut(), commandLine.getColorScheme());
            }

            if (helpType == HelpType.VERSION) {
                helpTarget.printVersionHelp(commandLine.getOut(), commandLine.getColorScheme().ansi());
            }
            return true;
        } catch (CommandLine.ParameterException e) {
            throw translateParameterException(e);
        } catch (CommandLine.PicocliException e) {
            throw translateGenericParsingException(e);
        }
    }

    private HelpType getRequestedHelpType() {
        if (parseResult.isUsageHelpRequested() || (parseResult.subcommand() != null && parseResult.subcommand().isUsageHelpRequested())) {
            return HelpType.USAGE;
        }

        if (parseResult.isVersionHelpRequested() || (parseResult.subcommand() != null && parseResult.subcommand().isVersionHelpRequested())) {
            return HelpType.VERSION;
        }

        return HelpType.NONE;
    }

    private CommandLine getCommandRequestingHelp() {
        if (parseResult.subcommand() != null) {
            return parseResult.subcommand().asCommandLineList().get(0);
        } else if (parseResult.hasMatchedOption(CliOptions.LANG_FULL_NAME)) {
            return commandLine.getSubcommands().get(options.language.getIdentifier());
        }
        return commandLine;
    }

    private CliException translateParameterException(CommandLine.ParameterException e) {
        if (e.getArgSpec() != null && e.getArgSpec().isOption()
                && Arrays.asList(((CommandLine.Model.OptionSpec) e.getArgSpec()).names()).contains("-l")) {
            return new CliException(
                    String.format(UNKNOWN_LANGUAGE_EXCEPTION, e.getValue(), String.join(", ", LanguageLoader.getAllAvailableLanguageIdentifiers())));
        }
        return translateGenericParsingException(e);
    }

    private CliException translateGenericParsingException(Throwable baseException) {
        return new CliException("Error during parsing", baseException);
    }

    /**
     * If {@link #parse()} has not been called yet, this will be empty, otherwise it will be a valid object.
     * @return The parsed cli options.
     */
    public CliOptions getCliOptions() {
        return options;
    }

    /**
     * Resolves the language selected by the cli arguments.
     * @return The selected language
     * @throws CliException In the event the language cannot be resolved. Should not happen under normal circumstances.
     */
    public Language getSelectedLanguage() throws CliException {
        if (this.parseResult.subcommand() == null) {
            return this.options.language;
        }

        ParseResult subcommand = this.parseResult.subcommand();

        Language language = LanguageLoader.getLanguage(subcommand.commandSpec().name()).orElseThrow(() -> new CliException(IMPOSSIBLE_EXCEPTION));

        LanguageOptions languageOptions = language.getOptions();
        languageOptions.getOptionsAsList().forEach(option -> {
            if (subcommand.hasMatchedOption(option.getNameAsUnixParameter())) {
                option.setValue(subcommand.matchedOptionValue(option.getNameAsUnixParameter(), null));
            }
        });
        return language;
    }

    private String generateDescription() {
        var randomDescription = DESCRIPTIONS[RANDOM.nextInt(DESCRIPTIONS.length)];
        return String.format(DESCRIPTION_PATTERN, randomDescription, CREDITS);
    }

    /**
     * Returns the file to display when using --move VIEW. The result can be null, if no file was selected.
     * @return The file to show
     * @throws CliException If multiple options would be valid
     */
    public Path getFileForViewMode() throws CliException {
        List<File> validOptions = new ArrayList<>(List.of(this.options.rootDirectory));

        validOptions.addAll(List.of(this.options.newDirectories));
        validOptions.addAll(List.of(this.options.oldDirectories));

        if (this.parseResult.hasMatchedOption(RESULT_FILE_OPTION_NAME)) {
            validOptions.add(new File(this.options.resultFile));
        }

        return switch (validOptions.size()) {
            case 0 -> null;
            case 1 -> validOptions.getFirst().toPath();
            default -> throw new CliException(AMBIGUOUS_VIEW_FILE);
        };
    }

    private enum HelpType {
        NONE,
        USAGE,
        VERSION
    }
}
