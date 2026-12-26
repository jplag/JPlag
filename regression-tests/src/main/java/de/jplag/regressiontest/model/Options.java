package de.jplag.regressiontest.model;

import java.util.Arrays;
import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * The object contains required options for the regression tests which are important for the test suite.
 * @param minimumMatchLengths an array of minimum match length thresholds
 * @param baseCodeDirectory the base directory path for code files
 */
public record Options(@JsonProperty Integer[] minimumMatchLengths, @JsonProperty String baseCodeDirectory) {

    private static final int[] defaultTokenMatches = {3, 9};

    /**
     * Initializes a new options object with minimumMatchLength and baseCodeDirectory both being null.
     */
    public Options() {
        this(null, null);
    }

    /**
     * Builds the list of all token matches that should be checked. That means all values from minimumMatchLengths and the
     * default values (3 and 9).
     * @return The values
     */
    public int[] getMinimumMatchLengths() {
        Integer[] configuredValues = minimumMatchLengths;
        if (configuredValues == null) {
            configuredValues = new Integer[0];
        }

        int[] values = new int[configuredValues.length + defaultTokenMatches.length];
        System.arraycopy(defaultTokenMatches, 0, values, 0, defaultTokenMatches.length);
        for (int i = 0; i < configuredValues.length; i++) {
            values[defaultTokenMatches.length + i] = configuredValues[i];
        }

        return values;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (o == null || getClass() != o.getClass()) {
            return false;
        }
        Options options = (Options) o;
        return Arrays.equals(minimumMatchLengths, options.minimumMatchLengths) && Objects.equals(baseCodeDirectory, options.baseCodeDirectory);
    }

    @Override
    public int hashCode() {
        int result = Objects.hash(baseCodeDirectory);
        return 31 * result + Arrays.hashCode(minimumMatchLengths);
    }

    @Override
    public String toString() {
        return "Options{" + "minimumMatchLengths=" + Arrays.toString(minimumMatchLengths) + ", baseCodeDirectory='" + baseCodeDirectory + '\'' + '}';
    }
}
