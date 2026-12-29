package dev.notalpha.dashloader;

import dev.notalpha.dashloader.io.Serializer;
import dev.notalpha.dashloader.io.data.CacheInfo;
import net.minecraftforge.fml.loading.moddiscovery.ModInfo;
import org.apache.commons.codec.digest.DigestUtils;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.util.ArrayList;
import java.util.Comparator;


public final class DashLoader {
	public static final Logger LOG = LogManager.getLogger("DashLoader");
	public static final Serializer<CacheInfo> METADATA_SERIALIZER = new Serializer<>(CacheInfo.class);
	public static final String MOD_HASH;

	static {
		ArrayList<ModInfo> versions = new ArrayList<>(Platform.mods());
		versions.sort(Comparator.comparing(ModInfo::getModId));

		StringBuilder stringBuilder = new StringBuilder();
		for (int i = 0; i < versions.size(); i++) {
			ModInfo mod = versions.get(i);
			stringBuilder.append(i).append("$").append(mod.getModId()).append('&').append(mod.getVersion());
		}

		MOD_HASH = DigestUtils.md5Hex(stringBuilder.toString()).toUpperCase();
	}

	@SuppressWarnings("EmptyMethod")
	public static void bootstrap() {
	}

	private DashLoader() {
	}
}
