package de.jplag.options;

/**
 * The configuration for clustering. Is either an instance of {@link Enabled} or {@link Disabled}.
 */
public sealed interface ClusteringConfiguration {
    /**
     * The default configuration
     */
    ClusteringConfiguration.Enabled DEFAULT = new Enabled(SimilarityMetric.AVG, ClusteringAlgorithm.Spectral.DEFAULT,
            new ClusteringPreprocessing.Cdf());

    /**
     * @return True if the configuration is enabled
     */
    boolean isEnabled();

    /**
     * @return This as an instance of {@link Enabled}. Fails if the configuration is disabled.
     * @throws IllegalStateException If the configuration is disabled
     */
    default ClusteringConfiguration.Enabled asEnabled() {
        if (this instanceof Enabled e) {
            return e;
        }

        throw new IllegalStateException("Clustering is disabled");
    }

    /**
     * Disabled clustering altogether
     */
    record Disabled() implements ClusteringConfiguration {
        @Override
        public boolean isEnabled() {
            return false;
        }

        @Override
        public String toString() {
            return "Disabled{}";
        }
    }

    /**
     * Enables clustering
     * @param similarityMetric The metric to form clusters by
     * @param algorithm The algorithm to be used
     * @param preprocessing The preprocessing to be used
     */
    record Enabled(SimilarityMetric similarityMetric, ClusteringAlgorithm algorithm, ClusteringPreprocessing preprocessing)
            implements ClusteringConfiguration {
        @Override
        public boolean isEnabled() {
            return true;
        }

        @Override
        public String toString() {
            return "Enabled{" + "algorithm=" + algorithm + ", preprocessing=" + preprocessing + '}';
        }
    }
}
