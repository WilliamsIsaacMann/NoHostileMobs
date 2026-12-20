package itamio.nohostilemobs;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityList;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.event.entity.living.LivingSpawnEvent;
import net.minecraftforge.fml.common.eventhandler.Event.Result;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Denies spawn checks for blocked mob ids, exactly like the original 1.12.2 mod. */
public final class MobSpawnHandler {
    @SubscribeEvent
    public void onCheckSpawn(LivingSpawnEvent.CheckSpawn event) {
        if (!(event.getEntity() instanceof EntityLiving)) {
            return;
        }
        ResourceLocation id = EntityList.getKey((EntityLiving) event.getEntity());
        if (id != null && NoHostileMobsRules.isBlocked(id.toString())) {
            event.setResult(Result.DENY);
        }
    }
}
