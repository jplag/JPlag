package de.jplag.cli.server.configuration.handlers;

import de.jplag.Language;
import de.jplag.LanguageLoader;
import de.jplag.Submission;
import de.jplag.SubmissionSetBuilder;
import de.jplag.cli.server.configuration.ConfigurationState;
import de.jplag.cli.server.configuration.configurationDTO.LanguageData;
import de.jplag.cli.server.configuration.configurationDTO.LanguageResponse;
import de.jplag.cli.server.configuration.configurationDTO.SubmissionData;
import de.jplag.cli.server.configuration.configurationDTO.SubmissionResponse;
import de.jplag.exceptions.ExitException;
import de.jplag.options.SubmissionFileOptions;

import java.nio.file.Path;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Handles the configuration ui endpoint for specifying submission directories
 */
public class SubmissionFilesHandler extends RoutingHandler<SubmissionData, SubmissionResponse> {

    /**
     * Creates a new SubmissionFilesHandler
     * @param state Shared state object of the configuration process
     */
    public SubmissionFilesHandler(ConfigurationState state) {
        super(state);
    }


    @Override
    protected SubmissionResponse handle(SubmissionData data) {
        state.submissionFileOptions = new SubmissionFileOptions(data.newSubmissions().stream().map(Path::of).collect(Collectors.toSet()), data.oldSubmissions().stream().map(Path::of).collect(Collectors.toSet()), Path.of(data.baseCode()));
        try {
            state.submissionSet = new SubmissionSetBuilder(state.submissionFileOptions).buildSubmissionSet();
        } catch (ExitException e) {
            return null;
        }
        Map<String, Integer> submissionsWithLanguage = new HashMap<>();
        Collection<Language> languages = LanguageLoader.getAllAvailableLanguages().values();
        for (Language language : languages) {
            int counter = 0;
            for (Submission submission : state.submissionSet.getSubmissions()) {
                if (submission.getFiles().stream().anyMatch(file -> language.fileExtensions().stream().anyMatch(file::endsWith))) {
                    counter++;
                }
            }
            submissionsWithLanguage.put(language.getIdentifier(), counter);
        }

        return new SubmissionResponse(state.submissionSet.numberOfSubmissions(), 0, submissionsWithLanguage);
    }

    @Override
    protected String getHandleErrorMessage() {
        return "Could not find submission files";
    }
}
