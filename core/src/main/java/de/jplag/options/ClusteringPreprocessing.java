package de.jplag.options;

import de.jplag.clustering.ClusteringPreprocessor;
import de.jplag.clustering.preprocessors.CumulativeDistributionFunctionPreprocessor;
import de.jplag.clustering.preprocessors.PercentileThresholdProcessor;
import de.jplag.clustering.preprocessors.ThresholdPreprocessor;

/**
 * Configures the type of preprocessing to use
 */
public sealed interface ClusteringPreprocessing {
    /**
     * Initializes the preprocessor Returns null if preprocessing is disabled
     * @return The configured preprocessor
     */
    ClusteringPreprocessor initialize();

    /**
     * @return True, if preprocessing is enabled
     */
    boolean isEnabled();

    /**
     * Disables preprocessing
     */
    record None() implements ClusteringPreprocessing {
        @Override
        public String toString() {
            return "None{}";
        }

        @Override
        public ClusteringPreprocessor initialize() {
            return null;
        }

        @Override
        public boolean isEnabled() {
            return false;
        }
    }

    /**
     * Uses the cumulative distribution function preprocessor
     * @see CumulativeDistributionFunctionPreprocessor
     */
    record Cdf() implements ClusteringPreprocessing {
        @Override
        public String toString() {
            return "Cdf{}";
        }

        @Override
        public ClusteringPreprocessor initialize() {
            return new CumulativeDistributionFunctionPreprocessor();
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
    }

    /**
     * Uses percentile preprocessing
     * @param value up to which percentile of similarities the percentile-preprocessor zeroes out the similarities
     * @see PercentileThresholdProcessor
     */
    record Percentile(double value) implements ClusteringPreprocessing {
        @Override
        public String toString() {
            return "Percentile{" + "value=" + value + '}';
        }

        @Override
        public ClusteringPreprocessor initialize() {
            return new PercentileThresholdProcessor(value);
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
    }

    /**
     * Uses the threshold preprocessor
     * @param value up to which similarity the threshold-preprocessor zeroes out the similarities
     * @see ThresholdPreprocessor
     */
    record Threshold(double value) implements ClusteringPreprocessing {
        @Override
        public String toString() {
            return "Threshold{" + "value=" + value + '}';
        }

        @Override
        public ClusteringPreprocessor initialize() {
            return new ThresholdPreprocessor(value);
        }

        @Override
        public boolean isEnabled() {
            return true;
        }
    }
}
