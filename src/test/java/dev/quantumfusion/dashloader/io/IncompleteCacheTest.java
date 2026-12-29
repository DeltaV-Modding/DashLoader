package dev.quantumfusion.dashloader.io;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

// Regression: closing the game while saving left a half written cache that the next launch tried to load.
class IncompleteCacheTest {
	@Test
	void halfWrittenCacheIsDroppedAndCompleteOneIsKept(@TempDir Path root) throws Exception {
		IOHandler io = new IOHandler(root);
		io.setCacheArea("mods");
		io.setSubCacheArea("packs");
		Path dir = Files.createDirectories(root.resolve("mods/packs"));

		Files.createFile(dir.resolve("modeldata.dld"));
		assertFalse(io.cacheExists());
		assertFalse(Files.exists(dir));

		Files.createDirectories(dir);
		Files.createFile(dir.resolve("mappingdata.dld"));
		assertTrue(io.cacheExists());
	}
}
