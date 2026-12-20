package itamio.nohostilemobs;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

public final class NoHostileMobsMod implements ModInitializer {
    @Override
    public void onInitialize() {
        NoHostileMobsRules.init(FabricLoader.getInstance().getConfigDir());
    }
}
