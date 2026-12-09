package de.jplag.options;

import de.jplag.clustering.algorithm.AgglomerativeClustering;
import de.jplag.clustering.algorithm.GenericClusteringAlgorithm;
import de.jplag.clustering.algorithm.InterClusterSimilarity;
import de.jplag.clustering.algorithm.SpectralClustering;

/**
 * Provides the configuration for the supported clustering algorithms
 */
public sealed interface ClusteringAlgorithm {
    /**
     * Initializes the algorithm
     * @return A configured instance of the respective algorithm
     */
    GenericClusteringAlgorithm initialize();

    /**
     * Configures a spectral clustering
     * @param bandwidth The kernel bandwidth for the matern kernel used in the Gaussian process for the automatic search for
     * the number of clusters in spectral clustering. Affects the runtime and results of the spectral clustering.
     * @param gaussianProcessVariance This is the assumed level of noise in the evaluation results of a spectral clustering.
     * Acts as normalization parameter for the Gaussian Process. The default setting works well with similarity scores in
     * the range between zero and one. Affects the results of the spectral clustering.
     * @param minRuns The minimal number of times the kMeans algorithm is run for the spectral clustering. These runs will
     * use predefined numbers of clusters and will not use the Bayesian optimization to determine the number of clusters.
     * @param maxRuns The maximal number of times the kMeans algorithm is run during the Bayesian optimization for spectral
     * clustering. The Bayesian optimization may be stopped before, when no more maxima of the acquisition-function are
     * found.
     * @param kMeansIterationsPerRun Maximum number of iterations of the kMeans clustering per run during spectral
     * clustering.
     * @see SpectralClustering
     */
    record Spectral(double bandwidth, double gaussianProcessVariance, int minRuns, int maxRuns, int kMeansIterationsPerRun)
            implements ClusteringAlgorithm {
        /**
         * An instance with default values
         */
        public static final Spectral DEFAULT = new Spectral(20.f, .05 * .05, 5, 50, 200);

        @Override
        public String toString() {
            return "Spectral{" + "bandwidth=" + bandwidth + ", gaussianProcessVariance=" + gaussianProcessVariance + ", minRuns=" + minRuns
                    + ", maxRuns=" + maxRuns + ", kMeansIterationsPerRun=" + kMeansIterationsPerRun + '}';
        }

        @Override
        public GenericClusteringAlgorithm initialize() {
            return new SpectralClustering(this);
        }
    }

    /**
     * Configures agglomerative clustering
     * @param threshold Agglomerative clustering will merge clusters that have a similarity higher than this threshold.
     * @param interClusterSimilarity Similarity measure between clusters in agglomerative clustering
     * @see AgglomerativeClustering
     */
    record Agglomerative(double threshold, InterClusterSimilarity interClusterSimilarity) implements ClusteringAlgorithm {
        /**
         * An instance with default values
         */
        public static final Agglomerative DEFAULT = new Agglomerative(.2, InterClusterSimilarity.AVERAGE);

        @Override
        public String toString() {
            return "Agglomerative{" + "threshold=" + threshold + ", interClusterSimilarity=" + interClusterSimilarity + '}';
        }

        @Override
        public GenericClusteringAlgorithm initialize() {
            return new AgglomerativeClustering(this);
        }
    }
}
