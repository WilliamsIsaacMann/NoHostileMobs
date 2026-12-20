package itamio.nohostilemobs_test;

import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;

@Mod("nohostilemobs_test")
public final class SpawnProbeForgeMod {
    private static int ticks;

    public SpawnProbeForgeMod() {
        TickEvent.ServerTickEvent.Post.BUS.addListener(event -> SpawnProbe.onTick(event.server(), ++ticks));
    }
}
