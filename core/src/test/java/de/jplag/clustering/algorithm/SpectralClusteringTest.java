package de.jplag.clustering.algorithm;

import java.util.Collection;

import org.junit.jupiter.api.Test;

import de.jplag.options.ClusteringAlgorithm;

class SpectralClusteringTest {

    @Test
    void test() {
        for (ClusteringData testData : ClusteringData.values()) {
            GenericClusteringAlgorithm clustering = ClusteringAlgorithm.Spectral.DEFAULT.initialize();
            Collection<Collection<Integer>> result = clustering.cluster(testData.getSimilarity());
            testData.assertValid(result);
        }
    }
}
