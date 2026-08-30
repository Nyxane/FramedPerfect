package dev.nyxane.framedperfect.common.registrar;

import dev.nyxane.framedperfect.FramedPerfect;
import dev.nyxane.framedperfect.common.entities.FreeFrameEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class EntityTypeRegistry {
  public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, FramedPerfect.MODID);
  
  public static final DeferredHolder<EntityType<?>, EntityType<FreeFrameEntity>> FREE_FRAME_ENTITY = register(
    "free_frame",
    EntityType.Builder.<FreeFrameEntity>of(FreeFrameEntity::new,
        MobCategory.MISC)
      .eyeHeight(0.0f)
      .clientTrackingRange(10)
      .updateInterval(Integer.MAX_VALUE)
  );
  
  private static <T extends Entity> DeferredHolder<EntityType<?>, EntityType<T>> register(String key, EntityType.Builder<T> builder) {
    return ENTITY_TYPES.register(key, () -> builder.build(key));
  }
}
