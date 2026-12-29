package net.quantumfusion.dashloader.misc;

import io.activej.serializer.annotations.Deserialize;
import io.activej.serializer.annotations.Serialize;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.fabricmc.loader.api.metadata.ModMetadata;
import net.quantumfusion.dashloader.DashLoader;
import net.quantumfusion.dashloader.util.ReloadEnum;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;

public class DashMetadata {

    @Serialize(order = 0)
    public long modInfo;
    @Serialize(order = 1)
    public double dashFormatVersion;


    public DashMetadata(@Deserialize("modInfo") long modInfo,
                        @Deserialize("dashFormatVersion") double dashFormatVersion) {
        this.modInfo = modInfo;
        this.dashFormatVersion = dashFormatVersion;
    }

    /**
     * <h1>Alpha stroke code</h1>
     * <h2>if you change it someone will get their kneecaps removed</h2>
     *
     * @return version to compare
     */
    public static DashMetadata create() {
        Map<String, String> mods = new HashMap<>();
        for (ModContainer modContainer : FabricLoader.getInstance().getAllMods()) {
            ModMetadata metadata = modContainer.getMetadata();
            mods.put(metadata.getId(), metadata.getVersion().getFriendlyString());
        }
        return new DashMetadata(hashMods(mods), DashLoader.formatVersion);
    }

    static long hashMods(Map<String, String> mods) {
        // a plain sum of characters missed swapped mods and reordered version digits
        long out = 420;
        for (Map.Entry<String, String> mod : new TreeMap<>(mods).entrySet()) {
            out = out * 31 + mod.getKey().hashCode();
            out = out * 31 + mod.getValue().hashCode();
        }
        return out;
    }

    public ReloadEnum getState(DashMetadata old) {
        return modInfo != old.modInfo ? ReloadEnum.MOD_CHANGE : dashFormatVersion != old.dashFormatVersion ? ReloadEnum.FORMAT_CHANGE : ReloadEnum.ACCEPT;
    }
}
