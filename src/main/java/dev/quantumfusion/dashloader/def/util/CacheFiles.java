package dev.quantumfusion.dashloader.def.util;

import java.nio.file.Files;
import java.nio.file.Path;

public final class CacheFiles {
	private CacheFiles() {
	}

	/** The mappings are written last, so without them the save was killed halfway. */
	public static boolean isComplete(Path cacheDir) {
		return Files.exists(cacheDir.resolve("mappingdata.dld"));
	}
}
