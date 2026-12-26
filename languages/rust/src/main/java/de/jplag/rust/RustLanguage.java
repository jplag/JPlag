package de.jplag.rust;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * This represents the Rust language as a language supported by JPlag.
 */
@AutoService(Language.class)
public class RustLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".rs");
    }

    @Override
    public String getName() {
        return "Rust";
    }

    @Override
    public String getIdentifier() {
        return "rust";
    }

    @Override
    public int minimumMatchLength() {
        return 8;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Supports version 1.60.0";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new RustParserAdapter().parse(files);
    }
}
