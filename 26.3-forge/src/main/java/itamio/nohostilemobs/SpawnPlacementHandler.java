package itamio.nohostilemobs;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraftforge.event.entity.living.MobSpawnEvent;
import net.minecraftforge.eventbus.api.listener.SubscribeEvent;
import net.minecraftforge.common.util.Result;

/** Denies the spawn placement check for blocked mob ids. */
public final class SpawnPlacementHandler {
    @SubscribeEvent
    public void onSpawnPlacementCheck(MobSpawnEvent.SpawnPlacementCheck event) {
        EntityType<?> type = event.getEntityType();
        if (NoHostileMobsRules.isBlocked(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())) {
            event.setResult(Result.DENY);
        }
    }
}
