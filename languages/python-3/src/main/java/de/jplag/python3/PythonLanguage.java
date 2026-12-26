package de.jplag.python3;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * Language facade for Python 3.
 */
@AutoService(Language.class)
public class PythonLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".py");
    }

    @Override
    public String getName() {
        return "Python";
    }

    @Override
    public String getIdentifier() {
        return "python3";
    }

    @Override
    public int minimumMatchLength() {
        return 12;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Supports python 3.6";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new PythonParserAdapter().parse(files);
    }
}
