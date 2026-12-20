package itamio.nohostilemobs;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.common.NeoForge;

@Mod(NoHostileMobsMod.MODID)
public final class NoHostileMobsMod {
    public static final String MODID = "nohostilemobs";

    public NoHostileMobsMod(IEventBus modEventBus) {
        NoHostileMobsRules.init(FMLPaths.CONFIGDIR.get());
        NeoForge.EVENT_BUS.register(new SpawnPlacementHandler());
    }
}
