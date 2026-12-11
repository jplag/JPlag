package de.jplag.clustering;

import de.jplag.clustering.algorithm.AgglomerativeClustering;
import de.jplag.clustering.algorithm.SpectralClustering;

/**
 * Choosable clustering algorithms.
 * @deprecated Use {@link de.jplag.options.ClusteringAlgorithm} instead
 */
@Deprecated(since = "7.0.0", forRemoval = true)
public enum ClusteringAlgorithm {
    /**
     * {@link AgglomerativeClustering}.
     */
    AGGLOMERATIVE,
    /**
     * {@link SpectralClustering}.
     */
    SPECTRAL
}
