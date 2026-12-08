package dev.notalpha.dashloader.client.blockstate;

import net.minecraft.SharedConstants;
import net.minecraft.client.resources.model.BlockStateDefinitions;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

// Regression: item frame fake states were uncacheable, so a cached load lost their models.
class DashBlockStateTest {
	@BeforeAll
	static void bootstrap() {
		SharedConstants.tryDetectVersion();
		Bootstrap.bootStrap();
	}

	@Test
	void itemFrameFakeStatesRoundTrip() {
		for (boolean glow : new boolean[]{false, true}) {
			for (boolean map : new boolean[]{false, true}) {
				var state = BlockStateDefinitions.getItemFrameFakeState(glow, map);
				// Fake states never touch the writer or reader.
				assertSame(state, new DashBlockState(state, null).export(null));
			}
		}
	}
}
