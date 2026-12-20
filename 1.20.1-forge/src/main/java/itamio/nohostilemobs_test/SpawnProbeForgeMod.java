package itamio.nohostilemobs_test;

import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("nohostilemobs_test")
public final class SpawnProbeForgeMod {
    private static int ticks;

    public SpawnProbeForgeMod() {
        MinecraftForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(TickEvent.ServerTickEvent event) {
        ticks++;
        SpawnProbe.onTick(event.getServer(), ticks);
    }
}
