package itamio.nohostilemobs_test;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.ServerTickEvent;

@Mod("nohostilemobs_test")
public final class SpawnProbeNeoForgeMod {
    private static int ticks;

    public SpawnProbeNeoForgeMod(IEventBus bus) {
        NeoForge.EVENT_BUS.register(this);
    }

    @SubscribeEvent
    public void onTick(ServerTickEvent.Post event) {
        ticks++;
        SpawnProbe.onTick(event.getServer(), ticks);
    }
}
