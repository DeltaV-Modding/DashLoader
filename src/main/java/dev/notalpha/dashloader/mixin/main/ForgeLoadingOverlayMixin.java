package dev.notalpha.dashloader.mixin.main;

import dev.notalpha.dashloader.client.ReloadFinished;
import net.minecraft.client.MinecraftClient;
import net.minecraftforge.client.loading.ForgeLoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// Forge replaces the vanilla loading screen on startup and overrides render completely
@Mixin(value = ForgeLoadingOverlay.class, remap = false)
public class ForgeLoadingOverlayMixin {
	// render is only called that in development, m_88315_ is its name in the game
	@Inject(
			method = {"render", "m_88315_"},
			at = @At(value = "INVOKE", target = "Lnet/minecraftforge/fml/earlydisplay/DisplayWindow;close()V", shift = At.Shift.AFTER)
	)
	private void done(CallbackInfo ci) {
		ReloadFinished.run(MinecraftClient.getInstance());
	}
}
