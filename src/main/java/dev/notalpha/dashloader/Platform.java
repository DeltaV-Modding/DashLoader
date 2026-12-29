package dev.notalpha.dashloader;

import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLLoader;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.fml.loading.LoadingModList;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;

import java.nio.file.Path;
import java.util.List;

/** Everything DashLoader asks the mod loader. Has to work before mods are constructed. */
public final class Platform {
	private Platform() {
	}

	public static List<ModInfo> mods() {
		return LoadingModList.get().getMods();
	}

	public static boolean isModLoaded(String id) {
		return LoadingModList.get().getModFileById(id) != null;
	}

	public static Path configDir() {
		return FMLPaths.CONFIGDIR.get();
	}

	public static boolean isClient() {
		return FMLEnvironment.dist.isClient();
	}

	public static boolean isDevelopment() {
		return !FMLLoader.isProduction();
	}
}
