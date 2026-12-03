package de.jplag.cli.server.configuration.handlers;

import de.jplag.Language;
import de.jplag.LanguageLoader;
import de.jplag.Submission;
import de.jplag.cli.server.ResponseData;
import de.jplag.cli.server.configuration.ConfigurationState;
import de.jplag.cli.server.configuration.configurationDTO.LanguageData;
import de.jplag.cli.server.configuration.configurationDTO.LanguageResponse;
import de.jplag.exceptions.ExitException;
import de.jplag.multilang.MultiLanguage;
import de.jplag.multilang.MultiLanguageOptions;
import de.jplag.options.ParsingOptions;

import java.util.ArrayList;
import java.util.InputMismatchException;
import java.util.List;
import java.util.Optional;

/**
 * Handles the configuration ui endpoint for specifying the languages
 */
public class LanguageHandler extends RoutingHandler<List<LanguageData>, LanguageResponse> {

    /**
     * Creates a new LanguageHandler
     * @param state Shared state object of the configuration process
     */
    public LanguageHandler(ConfigurationState state) {
        super(state);
    }

    @Override
    protected ResponseData handle(List<LanguageData> data) {
        List<Language> languages;
        try {
            languages = data.stream().map(this::getLanguage).toList();
        } catch (InputMismatchException e) {
            return buildErrorResponse("Error fetching languages: " + e.getMessage());
        }
        if (languages.size() == 1) {
            state.parsingOptions = new ParsingOptions(languages.getFirst());
        } else {
            MultiLanguageOptions options = new MultiLanguageOptions();
            // TODO: set languages
            MultiLanguage multiLanguage = new MultiLanguage();
            state.parsingOptions = new ParsingOptions(multiLanguage);
        }
        try {
            state.submissionSet.parse(state.parsingOptions);
        } catch (ExitException e) {
            return buildErrorResponse("Could not parse submissions: e");
        }

        return buildResponse(new LanguageResponse(
                state.submissionSet.getSubmissions().size(),
                state.submissionSet.getInvalidSubmissions().size(),
                state.submissionSet.getSubmissions().stream().mapToInt(Submission::getNumberOfTokens).average().orElse(0),
                state.submissionSet.getSubmissions().stream().mapToInt(Submission::getNumberOfTokens).sum()
        ));
    }

    private Language getLanguage(LanguageData data) throws RuntimeException {
        Optional<Language> languageOptional = LanguageLoader.getLanguage(data.identifier());
        if (languageOptional.isEmpty()) {
            throw new InputMismatchException("Language not found: " + data.identifier());
        }
        Language language = languageOptional.get();
        // TODO: set mmt and normalize
        return language;
    }
}
