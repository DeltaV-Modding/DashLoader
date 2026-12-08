package dev.notalpha.dashloader.mixin;

import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Regression: an unregistered StitcherAccessor made every save fail (524a693b).
class MixinRegistrationTest {
	private static final Path SOURCES = Path.of("src/main/java/dev/notalpha/dashloader/mixin");

	@Test
	void everyMixinIsRegisteredAndEveryEntryExists() throws IOException {
		Set<String> registered = new HashSet<>();
		try (var in = getClass().getResourceAsStream("/dashloader.mixins.json")) {
			String json = new String(in.readAllBytes(), StandardCharsets.UTF_8);
			// No Gson on the NeoForge test classpath, the entries are plain quoted class names.
			Matcher arrays = Pattern.compile("\"(?:mixins|client)\"\\s*:\\s*\\[(.*?)]", Pattern.DOTALL).matcher(json);
			while (arrays.find()) {
				Matcher entry = Pattern.compile("\"([^\"]+)\"").matcher(arrays.group(1));
				while (entry.find()) registered.add(entry.group(1));
			}
		}

		Set<String> declared = new HashSet<>();
		try (Stream<Path> files = Files.walk(SOURCES)) {
			files.filter(p -> p.toString().endsWith(".java")).forEach(p -> {
				try {
					if (Files.readString(p).contains("@Mixin(")) {
						String rel = SOURCES.relativize(p).toString().replace(java.io.File.separatorChar, '.');
						declared.add(rel.substring(0, rel.length() - ".java".length()));
					}
				} catch (IOException e) {
					throw new RuntimeException(e);
				}
			});
		}

		assertEquals(declared, registered);
	}
}
