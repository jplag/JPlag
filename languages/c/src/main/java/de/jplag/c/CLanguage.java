package de.jplag.c;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * Facade for the C language.
 */
@AutoService(Language.class)
public class CLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".cpp", ".cxx", ".c++", ".c", ".cc", ".h", ".hpp", ".hh", ".hxx");
    }

    @Override
    public String getName() {
        return "C";
    }

    @Override
    public String getIdentifier() {
        return "c";
    }

    @Override
    public int minimumMatchLength() {
        return 12;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Can parse code up to C99";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new Scanner().scan(files);
    }
}
