package dev.notalpha.dashloader.client;

import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.SpriteIdentifier;
import org.jetbrains.annotations.Nullable;

import java.util.function.Function;

// its lazy, but dash! Used for resolution of sprites.
public abstract class Dazy<V> {
	@Nullable
	private transient volatile V loaded;
	@Nullable
	private transient volatile Function<SpriteIdentifier, Sprite> loader;

	protected abstract V resolve(Function<SpriteIdentifier, Sprite> spriteLoader);

	// Reachable from the reload executor and the render thread at once, and reused across reloads
	public V get(Function<SpriteIdentifier, Sprite> spriteLoader) {
		V local = this.loaded;
		if (local != null && this.loader == spriteLoader) {
			return local;
		}

		synchronized (this) {
			local = this.loaded;
			if (local == null || this.loader != spriteLoader) {
				local = resolve(spriteLoader);
				this.loader = spriteLoader;
				this.loaded = local;
			}
			return local;
		}
	}
}
