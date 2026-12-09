package de.jplag.clustering.algorithm;

import java.util.Collection;

import org.junit.jupiter.api.Test;

class AgglomerativeClusteringTest {

    @Test
    void test() {
        for (ClusteringData testData : ClusteringData.values()) {
            GenericClusteringAlgorithm clustering = testData.getOptions().algorithm().initialize();
            Collection<Collection<Integer>> result = clustering.cluster(testData.getSimilarity());
            testData.assertValid(result);
        }
    }
}
