package dev.nyxane.framedperfect.common.tags;

import dev.nyxane.framedperfect.FramedPerfect;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class FreeFrameBlockTags {
  public static final TagKey<Block> USES_SPECIAL_COLLISION_SHAPE = TagKey.create(
    Registries.BLOCK,
    ResourceLocation.fromNamespaceAndPath(FramedPerfect.MODID, "uses_special_collision_shape")
  );
  
}
