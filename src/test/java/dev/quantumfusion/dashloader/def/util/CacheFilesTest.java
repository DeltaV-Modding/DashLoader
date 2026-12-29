package dev.quantumfusion.dashloader.def.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Regression: closing the game while saving left a half written cache that the next launch tried to load.
class CacheFilesTest {
	@Test
	void cacheOnlyCountsOnceTheMappingsAreWritten(@TempDir Path dir) throws Exception {
		Files.createFile(dir.resolve("modeldata.dld"));
		assertFalse(CacheFiles.isComplete(dir));

		Files.createFile(dir.resolve("mappingdata.dld"));
		assertTrue(CacheFiles.isComplete(dir));
	}
}
