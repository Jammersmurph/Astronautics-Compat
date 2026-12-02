package dev.jammersmurph.astronauticscompat;

public interface OxygenMachine {
    OxygenBuffer compat$oxygen();
    default void compat$dropLegacy() {}
}
