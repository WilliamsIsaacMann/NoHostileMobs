package itamio.nohostilemobs;

import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(NoHostileMobsMod.MODID)
public final class NoHostileMobsMod {
    public static final String MODID = "nohostilemobs";

    public NoHostileMobsMod() {
        NoHostileMobsRules.init(FMLPaths.CONFIGDIR.get());
        // Forge 7's event bus rejects register() for a class with a single listener;
        // subscribe to the specific event bus directly.
        MobSpawnEvent.SpawnPlacementCheck.BUS.addListener(new SpawnPlacementHandler()::onSpawnPlacementCheck);
    }
}
