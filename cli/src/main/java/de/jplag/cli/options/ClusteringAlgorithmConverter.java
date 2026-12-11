package de.jplag.cli.options;

import de.jplag.options.ClusteringAlgorithm;
import picocli.CommandLine;

/**
 * Converts the cli argument for the clustering algorithm
 */
public class ClusteringAlgorithmConverter implements CommandLine.ITypeConverter<Class<? extends ClusteringAlgorithm>> {
    @Override
    public Class<? extends ClusteringAlgorithm> convert(String name) throws Exception {
        for (Class<? extends ClusteringAlgorithm> permittedSubclass : (Class<? extends ClusteringAlgorithm>[]) ClusteringAlgorithm.class.getPermittedSubclasses()) {
            if (permittedSubclass.getSimpleName().equalsIgnoreCase(name)) {
                return permittedSubclass;
            }
        }

        throw new picocli.CommandLine.TypeConversionException(name + " is not a valid clustering algorithm");
    }
}
