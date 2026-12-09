package de.jplag.cli.options;

import picocli.CommandLine;

/**
 * Converts the default values for some specific types
 */
public class DefaultProvider implements CommandLine.IDefaultValueProvider {
    @Override
    public String defaultValue(CommandLine.Model.ArgSpec argSpec) throws Exception {
        if(Class.class.isAssignableFrom(argSpec.type())) {
            return ((Class<?>) argSpec.getValue()).getSimpleName();
        }

        return null; //use default provider
    }
}
