package itamio.nohostilemobs_test;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.level.block.Blocks;

import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;

/**
 * CI-only in-game probe: asks the game's own spawn placement gate whether a zombie may spawn
 * at a dark spot near the player. It uses only vanilla APIs, so the same jar also runs in the
 * negative control where the product mod is absent.
 */
public final class SpawnProbe {
    private SpawnProbe() {}

    private static final String PREFIX = "NOHOSTILEMOBS_TEST_RESULT:";
    private static final int ATTEMPTS_PER_POSITION = 5;
    private static final int[] Y_OFFSETS = {-1, -2, -3, -4};

    private static ServerPlayer player;
    private static int startTick = -1;
    private static int phase;
    private static int phaseTick;
    private static boolean finished;

    public static void onTick(MinecraftServer server, int tick) {
        if (finished || server == null) {
            return;
        }
        if (player == null) {
            List<ServerPlayer> players = server.getPlayerList().getPlayers();
            if (players.isEmpty()) {
                return;
            }
            player = players.get(0);
            startTick = tick;
            return;
        }
        if (tick - startTick < 40) {
            return;
        }
        if (phase == 0) {
            prepare(server);
            phase = 1;
            phaseTick = tick;
        } else if (tick - phaseTick >= 10) {
            check(server);
        }
    }

    /** Builds a guaranteed dark, valid spawn spot in the player's column. */
    private static void prepare(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer current = players.get(0);
        ServerLevel level = (ServerLevel) current.level();
        server.setDifficulty(Difficulty.NORMAL, true);
        BlockPos origin = current.blockPosition();
        for (int dy = -1; dy >= -5; dy--) {
            level.setBlockAndUpdate(new BlockPos(origin.getX(), origin.getY() + dy, origin.getZ()),
                    Blocks.STONE.defaultBlockState());
        }
    }

    private static void check(MinecraftServer server) {
        List<ServerPlayer> players = server.getPlayerList().getPlayers();
        if (players.isEmpty()) {
            return;
        }
        ServerPlayer current = players.get(0);
        ServerLevel level = (ServerLevel) current.level();
        BlockPos origin = current.blockPosition();
        int attempts = 0;
        int allowed = 0;
        StringBuilder byOffset = new StringBuilder();
        for (int dy : Y_OFFSETS) {
            BlockPos pos = new BlockPos(origin.getX(), origin.getY() + dy, origin.getZ());
            int allowedAt = 0;
            for (int i = 0; i < ATTEMPTS_PER_POSITION; i++) {
                attempts++;
                if (mobAllowed(level, pos)) {
                    allowedAt++;
                }
            }
            allowed += allowedAt;
            byOffset.append(byOffset.length() == 0 ? "" : ",").append(allowedAt);
        }
        boolean blocked = allowed == 0;
        String line = PREFIX + " " + (blocked ? "PASS" : "FAIL")
                + " blocked=" + blocked
                + " zombie_allowed=" + allowed
                + " attempts=" + attempts
                + " allowed_by_offset=" + byOffset
                + " origin=" + origin.getX() + "," + origin.getY() + "," + origin.getZ()
                + " reasons=";
        write(line);
        finished = true;
    }

    /** The vanilla gate the product hooks (spawn placement mixin / spawn placement event). */
    private static boolean mobAllowed(ServerLevel level, BlockPos pos) {
        return SpawnPlacements.checkSpawnRules(EntityTypes.ZOMBIE, level, EntitySpawnReason.NATURAL, pos, level.getRandom());
    }

    private static void write(String line) {
        byte[] bytes = (line + "\n").getBytes(StandardCharsets.UTF_8);
        for (String name : new String[] {"nhm-result.txt", "run/nhm-result.txt"}) {
            try {
                Path path = Paths.get(name);
                if (path.getParent() != null) {
                    Files.createDirectories(path.getParent());
                }
                Files.write(path, bytes);
            } catch (Exception ignored) {
                // The log line is the fallback signal in CI.
            }
        }
        System.out.println("[NHM_PROBE] " + line);
    }
}
