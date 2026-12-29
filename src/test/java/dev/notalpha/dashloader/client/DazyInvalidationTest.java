package dev.notalpha.dashloader.client;

import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.SpriteIdentifier;
import org.junit.jupiter.api.Test;

import java.util.function.Function;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class DazyInvalidationTest {
	private static final Function<SpriteIdentifier, Sprite> ATLAS = id -> null;
	private static final Function<SpriteIdentifier, Sprite> OTHER_ATLAS = id -> null;

	private static final class Counting extends Dazy<String> {
		int resolveCalls;

		@Override
		protected String resolve(Function<SpriteIdentifier, Sprite> spriteLoader) {
			this.resolveCalls++;
			return spriteLoader == ATLAS ? "vanilla" : "faithful";
		}
	}

	@Test
	void memoizesWithinOneAtlas() {
		Counting dazy = new Counting();

		String first = dazy.get(ATLAS);
		String second = dazy.get(ATLAS);

		assertSame(first, second);
		assertEquals(1, dazy.resolveCalls);
	}

	@Test
	void reResolvesOnANewAtlas() {
		Counting dazy = new Counting();

		dazy.get(ATLAS);
		dazy.get(OTHER_ATLAS);

		assertEquals(2, dazy.resolveCalls);
	}

	@Test
	void reResolvesWhenReturningToTheFirstAtlas() {
		Counting dazy = new Counting();

		dazy.get(ATLAS);
		dazy.get(OTHER_ATLAS);
		dazy.get(ATLAS);

		assertEquals(3, dazy.resolveCalls);
	}

	@Test
	void valueFollowsTheCurrentAtlas() {
		Counting dazy = new Counting();

		assertEquals("vanilla", dazy.get(ATLAS));
		assertEquals("faithful", dazy.get(OTHER_ATLAS));
		assertEquals("vanilla", dazy.get(ATLAS));
	}
}