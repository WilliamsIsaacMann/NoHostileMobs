package itamio.nohostilemobs;

import org.junit.jupiter.api.Test;

import java.util.Set;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class NoHostileMobsRulesTest {
    @Test
    void parsesAndNormalizesIds() {
        Set<String> ids = NoHostileMobsRules.parseBlockedMobs(
            "{\"blockedMobs\":[\" Minecraft:Zombie \",\"minecraft:skeleton\",\"minecraft:zombie\"]}");
        assertEquals(2, ids.size());
        assertTrue(ids.contains("minecraft:zombie"));
        assertTrue(ids.contains("minecraft:skeleton"));
    }

    @Test
    void emptyArrayBlocksNothing() {
        assertTrue(NoHostileMobsRules.parseBlockedMobs("{\"blockedMobs\":[]}").isEmpty());
    }

    @Test
    void rejectsMissingKey() {
        assertThrows(IllegalArgumentException.class,
            () -> NoHostileMobsRules.parseBlockedMobs("{}"));
    }

    @Test
    void rejectsNonStringEntries() {
        assertThrows(IllegalArgumentException.class,
            () -> NoHostileMobsRules.parseBlockedMobs("{\"blockedMobs\":[1]}"));
    }

    @Test
    void rejectsBrokenJson() {
        assertThrows(RuntimeException.class,
            () -> NoHostileMobsRules.parseBlockedMobs("{oops"));
    }

    @Test
    void defaultDocumentContainsTheOriginalHostileMobs() {
        Set<String> ids = NoHostileMobsRules.parseBlockedMobs(NoHostileMobsRules.defaultJson());
        assertTrue(ids.contains("minecraft:zombie"));
        assertTrue(ids.contains("minecraft:creeper"));
        assertTrue(ids.contains("minecraft:zombified_piglin"));
        assertFalse(ids.contains("minecraft:cow"));
    }
}
