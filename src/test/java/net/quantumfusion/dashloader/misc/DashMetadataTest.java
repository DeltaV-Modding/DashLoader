package net.quantumfusion.dashloader.misc;

import org.junit.jupiter.api.Test;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertNotEquals;

class DashMetadataTest {
    @Test
    void swappingOneModForAnotherChangesTheHash() {
        assertNotEquals(
                DashMetadata.hashMods(Collections.singletonMap("sodium", "1.0.0")),
                DashMetadata.hashMods(Collections.singletonMap("lithium", "1.0.0")));
    }

    @Test
    void reorderedVersionDigitsChangeTheHash() {
        assertNotEquals(
                DashMetadata.hashMods(Collections.singletonMap("sodium", "1.2.0")),
                DashMetadata.hashMods(Collections.singletonMap("sodium", "1.0.2")));
    }
}
