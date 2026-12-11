package de.jplag.clustering;

import de.jplag.clustering.preprocessors.CumulativeDistributionFunctionPreprocessor;
import de.jplag.clustering.preprocessors.PercentileThresholdProcessor;
import de.jplag.clustering.preprocessors.ThresholdPreprocessor;

/**
 * List of all usable {@link ClusteringPreprocessor}s.
 * @deprecated Use {@link de.jplag.options.ClusteringPreprocessing} instead
 */
@Deprecated(since = "7.0.0", forRemoval = true)
public enum Preprocessing {
    NONE,
    /** {@link CumulativeDistributionFunctionPreprocessor}. */
    CUMULATIVE_DISTRIBUTION_FUNCTION,
    /** {@link ThresholdPreprocessor}. */
    THRESHOLD,
    /** {@link PercentileThresholdProcessor}. */
    PERCENTILE
}
