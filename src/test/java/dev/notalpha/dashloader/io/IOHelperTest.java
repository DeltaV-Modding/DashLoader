package dev.notalpha.dashloader.io;

import dev.quantumfusion.hyphen.io.ByteBufferIO;
import dev.notalpha.taski.builtin.StepTask;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

// Regression: a cache file that is still mapped cannot be deleted on Windows.
class IOHelperTest {
	@ParameterizedTest
	@ValueSource(bytes = {0, 1})
	void cacheFileCanBeDeletedAfterSavingAndLoading(byte compression, @TempDir Path dir) throws Exception {
		Path file = dir.resolve("fragment-0.bin");
		ByteBuffer data = ByteBuffer.allocateDirect(8).order(ByteOrder.LITTLE_ENDIAN);
		data.putLong(0, 1234L);

		IOHelper.save(file, new StepTask("test"), ByteBufferIO.wrap(data), 8, compression);
		ByteBufferIO loaded = IOHelper.load(file);
		assertEquals(1234L, loaded.getLong());
		IOHelper.release(loaded);

		Files.delete(file);
		assertFalse(Files.exists(file));
	}
}
