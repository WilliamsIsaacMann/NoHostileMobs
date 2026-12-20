package itamio.nohostilemobs_test;

import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.util.math.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.World;
import net.minecraftforge.event.ForgeEventFactory;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/**
 * CI-only in-game probe for 1.12.2: fires the CheckSpawn event the product listens to.
 * It uses only Forge APIs, so the same jar also runs in the negative control.
 */
public final class SpawnProbe {
    private static final String PREFIX = "NOHOSTILEMOBS_TEST_RESULT:";
    private static boolean finished;

    @SubscribeEvent
    public void onServerTick(TickEvent.ServerTickEvent event) {
        if (finished || event.phase != TickEvent.Phase.END) {
            return;
        }
        MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
        if (server == null) {
            return;
        }
        World world = server.getWorld(0);
        if (world == null) {
            return;
        }
        BlockPos spawn = world.getSpawnPoint();
        int attempts = 20;
        int allowed = 0;
        for (int i = 0; i < attempts; i++) {
            EntityZombie zombie = new EntityZombie(world);
            Result result = ForgeEventFactory.canEntitySpawn(
                    zombie, world, spawn.getX() + 0.5F, spawn.getY(), spawn.getZ() + 0.5F, false);
            if (result != Result.DENY) {
                allowed++;
            }
        }
        boolean blocked = allowed == 0;
        String line = PREFIX + " " + (blocked ? "PASS" : "FAIL")
                + " blocked=" + blocked
                + " zombie_allowed=" + allowed
                + " attempts=" + attempts
                + " reasons=";
        write(line);
        finished = true;
    }

    private static void write(String line) {
        byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
        for (String name : new String[] {"nhm-result.txt", "run/nhm-result.txt"}) {
            try {
                Files.write(Paths.get(name), bytes);
            } catch (Exception ignored) {
                // The log line is the fallback signal in CI.
            }
        }
        System.out.println("[NHM_PROBE] " + line);
    }
}
