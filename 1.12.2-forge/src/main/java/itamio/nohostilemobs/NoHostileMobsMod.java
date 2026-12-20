package itamio.nohostilemobs;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

@Mod(modid = NoHostileMobsMod.MODID, name = NoHostileMobsMod.NAME, version = NoHostileMobsMod.VERSION)
public final class NoHostileMobsMod {
    public static final String MODID = "nohostilemobs";
    public static final String NAME = "No Hostile Mobs";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        NoHostileMobsRules.init(event.getSuggestedConfigurationFile().getParentFile().toPath());
        MinecraftForge.EVENT_BUS.register(new MobSpawnHandler());
    }
}
