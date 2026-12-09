package de.jplag.cli.options;

import de.jplag.options.ClusteringAlgorithm;

import java.util.ArrayList;
import java.util.Arrays;

/**
 * The list of all available clustering algorithms
 */
public class ClusteringAlgorithmCandidates extends ArrayList<String> {
    /**
     * New instance
     */
    public ClusteringAlgorithmCandidates() {
        super(Arrays.stream(ClusteringAlgorithm.class.getPermittedSubclasses()).map(Class::getSimpleName).toList());
    }
}
