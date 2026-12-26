package de.jplag.llvmir;

import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import de.jplag.Language;
import de.jplag.ParsingException;
import de.jplag.Token;

import com.google.auto.service.AutoService;

/**
 * The entry point for the ANTLR parser based LLVM IR language module.
 */
@AutoService(Language.class)
public class LLVMIRLanguage implements Language {

    @Override
    public List<String> fileExtensions() {
        return List.of(".ll");
    }

    @Override
    public String getName() {
        return "LLVM IR";
    }

    @Override
    public String getIdentifier() {
        return "llvmir";
    }

    @Override
    public int minimumMatchLength() {
        return 70;
    }

    @Override
    public String getVersionFlagInformation() {
        return "Compatible with version 15";
    }

    @Override
    public List<Token> parse(Set<Path> files, boolean normalize) throws ParsingException {
        return new LLVMIRParserAdapter().parse(files);

    }
}
