package itamio.nohostilemobs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLPaths;

@Mod(NoHostileMobsMod.MODID)
public final class NoHostileMobsMod {
    public static final String MODID = "nohostilemobs";

    public NoHostileMobsMod() {
        NoHostileMobsRules.init(FMLPaths.CONFIGDIR.get());
        MinecraftForge.EVENT_BUS.register(new SpawnPlacementHandler());
    }
}
