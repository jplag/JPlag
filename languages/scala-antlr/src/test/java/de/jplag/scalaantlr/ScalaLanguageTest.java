package de.jplag.scalaantlr;

import static de.jplag.scalaantlr.ScalaTokenType.APPLY;
import static de.jplag.scalaantlr.ScalaTokenType.ARGUMENT;
import static de.jplag.scalaantlr.ScalaTokenType.CLASS_BEGIN;
import static de.jplag.scalaantlr.ScalaTokenType.CLASS_END;
import static de.jplag.scalaantlr.ScalaTokenType.METHOD_BEGIN;
import static de.jplag.scalaantlr.ScalaTokenType.METHOD_DEF;
import static de.jplag.scalaantlr.ScalaTokenType.METHOD_END;

import java.nio.file.Path;

import de.jplag.testutils.LanguageModuleTest;
import de.jplag.testutils.datacollector.TestDataCollector;
import de.jplag.testutils.datacollector.TestSourceIgnoredLinesCollector;

/**
 * Tests for the scala language module
 */
public class ScalaLanguageTest extends LanguageModuleTest {
    /**
     * Constructs a Scala language test module with the appropriate language and token type.
     */
    public ScalaLanguageTest() {
        super(new ScalaLanguage(), ScalaTokenType.class);
    }

    @Override
    protected void collectTestData(TestDataCollector collector) {
        collector.testFile("Complete.scala").testCoverages();
        collector.testFile("Parser.scala").testSourceCoverage();

        collector.testFile("ShortExampleBraces.scala", "ShortExampleIndent.scala").testTokenSequence(CLASS_BEGIN, METHOD_DEF, METHOD_BEGIN, APPLY,
                ARGUMENT, METHOD_END, CLASS_END);

        collector.addTokenPositionTests("tokenPositions");
    }

    @Override
    protected Path getTestFileLocation() {
        return Path.of("src/test/resources/de/jplag/scalaantlr/");
    }

    @Override
    protected void configureIgnoredLines(TestSourceIgnoredLinesCollector collector) {
        collector.ignoreLinesByRegex("\\w*}\\w*");
        collector.ignoreLinesByRegex("\\w*\\)\\w*");
        collector.ignoreLinesByPrefix("//");
        collector.ignoreMultipleLines("/*", "*/");
        collector.ignoreLinesByContains("//ignore line");
    }
}
