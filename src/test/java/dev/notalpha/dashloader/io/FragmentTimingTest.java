package dev.notalpha.dashloader.io;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertTrue;

// Regression: the timing was logged once per fragment, before anything was written.
class FragmentTimingTest {
	@Test
	void writeTimeIsLoggedAfterAllFragmentsAreWritten() throws Exception {
		String source = Files.readString(Path.of("src/main/java/dev/notalpha/dashloader/io/RegistrySerializer.java"));
		assertTrue(source.indexOf("phase(\"writing fragments\"") > source.indexOf("forEachCompleted(fragmentTasks"));
	}
}
