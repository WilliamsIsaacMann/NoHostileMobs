package itamio.nohostilemobs.mixin;

import itamio.nohostilemobs.NoHostileMobsRules;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevelAccessor;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.entity.EntitySpawnReason;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Rejects the vanilla spawn placement check for blocked mob ids. This is the single
 * choke point used by natural spawning, mob spawners and trial spawners.
 */
@Mixin(SpawnPlacements.class)
public final class SpawnPlacementsMixin {
    @Inject(method = "checkSpawnRules", at = @At("HEAD"), cancellable = true)
    private static void nohostilemobs$blockSpawn(EntityType<?> type, ServerLevelAccessor level, EntitySpawnReason reason,
            BlockPos pos, RandomSource random, CallbackInfoReturnable<Boolean> cir) {
        if (NoHostileMobsRules.isBlocked(BuiltInRegistries.ENTITY_TYPE.getKey(type).toString())) {
            cir.setReturnValue(false);
        }
    }
}
