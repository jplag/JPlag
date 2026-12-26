package de.jplag.scheme;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * Scheme language module facade.
 */
@AutoService(Language.class)
public class SchemeLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".scm", ".ss");
    }

    @Override
    public String getName() {
        return "Scheme";
    }

    @Override
    public String getIdentifier() {
        return "scheme";
    }

    @Override
    public int minimumMatchLength() {
        return 13;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Unknown version";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new Parser().parse(files);
    }
}
