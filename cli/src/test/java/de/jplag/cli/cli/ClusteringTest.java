package de.jplag.cli.cli;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;

import org.junit.jupiter.api.Test;

import de.jplag.cli.test.CliArgument;
import de.jplag.cli.test.CliTest;
import de.jplag.exceptions.ExitException;
import de.jplag.options.ClusteringPreprocessing;
import de.jplag.options.JPlagOptions;

class ClusteringTest extends CliTest {
    private static final double CLUSTERING_TEST_PERCENTILE = .5;

    @Test
    void parseSkipClustering() throws ExitException, IOException {
        JPlagOptions options = runCliForOptions(args -> args.with(CliArgument.SKIP_CLUSTERING));
        assertFalse(options.clusteringConfiguration().isEnabled());
    }

    @Test
    void parseDefaultClustering() throws ExitException, IOException {
        JPlagOptions options = runCliForOptions();
        assertTrue(options.clusteringConfiguration().isEnabled());
    }

    @Test
    void parsePercentilePreProcessor() throws ExitException, IOException {
        JPlagOptions options = runCliForOptions(args -> args.with(CliArgument.CLUSTER_PP_PERCENTILE, CLUSTERING_TEST_PERCENTILE));

        assertInstanceOf(ClusteringPreprocessing.Percentile.class, options.clusteringConfiguration().asEnabled().preprocessing());
        assertEquals(CLUSTERING_TEST_PERCENTILE,
                ((ClusteringPreprocessing.Percentile) options.clusteringConfiguration().asEnabled().preprocessing()).value());
    }

    @Test
    void parseCdfPreProcessor() throws ExitException, IOException {
        JPlagOptions options = runCliForOptions(args -> args.with(CliArgument.CLUSTER_PP_CDF));
        assertInstanceOf(ClusteringPreprocessing.Cdf.class, options.clusteringConfiguration().asEnabled().preprocessing());
    }

    @Test
    void parseNoPreProcessor() throws ExitException, IOException {
        JPlagOptions options = runCliForOptions(args -> args.with(CliArgument.CLUSTER_PP_NONE));
        assertInstanceOf(ClusteringPreprocessing.None.class, options.clusteringConfiguration().asEnabled().preprocessing());
    }
}
