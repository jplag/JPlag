package de.jplag.kotlin;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * This represents the Kotlin language as a language supported by JPlag.
 */
@AutoService(Language.class)
public class KotlinLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".kt");
    }

    @Override
    public String getName() {
        return "Kotlin";
    }

    @Override
    public String getIdentifier() {
        return "kotlin";
    }

    @Override
    public int minimumMatchLength() {
        return 8;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Compatible with code for kotlin 1.3";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new KotlinParserAdapter().parse(files);
    }
}
