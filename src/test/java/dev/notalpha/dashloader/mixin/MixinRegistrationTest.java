package dev.notalpha.dashloader.mixin;

import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.Set;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.assertEquals;

// Regression: an unregistered StitcherAccessor made every save fail (524a693b).
class MixinRegistrationTest {
	private static final Path SOURCES = Path.of("src/main/java/dev/notalpha/dashloader/mixin");

	@Test
	void everyMixinIsRegisteredAndEveryEntryExists() throws IOException {
		Set<String> registered = new HashSet<>();
		try (var in = new InputStreamReader(getClass().getResourceAsStream("/dashloader.mixins.json"), StandardCharsets.UTF_8)) {
			var json = JsonParser.parseReader(in).getAsJsonObject();
			for (String key : new String[]{"mixins", "client"}) {
				if (json.has(key)) json.getAsJsonArray(key).forEach(e -> registered.add(e.getAsString()));
			}
		}

		registered.removeIf(name -> name.contains("$")); // nested, checked with their outer file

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
