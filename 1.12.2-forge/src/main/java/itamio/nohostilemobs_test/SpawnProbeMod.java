package itamio.nohostilemobs_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;

/** Test-only server-side probe. Never shipped in the product jar. */
@Mod(modid = SpawnProbeMod.MODID, name = SpawnProbeMod.NAME, version = SpawnProbeMod.VERSION,
        serverSideOnly = true, acceptableRemoteVersions = "*")
public final class SpawnProbeMod {
    public static final String MODID = "nohostilemobs_test";
    public static final String NAME = "No Hostile Mobs probe (test only)";
    public static final String VERSION = "1.0.0";

    @Mod.EventHandler
    public void preInit(FMLPreInitializationEvent event) {
        MinecraftForge.EVENT_BUS.register(new SpawnProbe());
    }
}
