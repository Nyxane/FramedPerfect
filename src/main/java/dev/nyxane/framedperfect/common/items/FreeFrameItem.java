package dev.nyxane.framedperfect.common.items;

import dev.nyxane.framedperfect.common.entities.FreeFrameEntity;
import dev.nyxane.framedperfect.common.registrar.EntityTypeRegistry;
import dev.nyxane.framedperfect.common.tags.FreeFrameBlockTags;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

import javax.annotation.ParametersAreNonnullByDefault;
import java.util.function.Consumer;


@ParametersAreNonnullByDefault
@MethodsReturnNonnullByDefault
public class FreeFrameItem extends Item {
  
  public FreeFrameItem(final Item.Properties properties) {
    super(properties);
  }
  
  @Override
  public InteractionResult useOn(final UseOnContext context) {
    UseOnContext recalculatedContext = recalculateContextForSpecialCollisionShapes(context);
    Level level = context.getLevel();
    Direction clickedFace = context.getClickedFace();
    
    BlockPlaceContext placeContext = new BlockPlaceContext(recalculatedContext);
    BlockPos blockPos = placeContext.getClickedPos();
    
    Vec3 normal = new Vec3(clickedFace.step());
    Vec3 center = Vec3.atCenterOf(blockPos);
    Vec3 click = placeContext.getClickLocation();
    
    Vec3 entityPos = center.add(normal.scale(click.subtract(center).dot(normal) + 0.03125));
    
    AABB spawnAABB = switch (clickedFace.getAxis()) {
      case X   -> AABB.ofSize(entityPos,0.0625F, 0.75F, 0.75F);
      case Y   -> AABB.ofSize(entityPos,0.75F, 0.0625F, 0.75F);
      case Z   -> AABB.ofSize(entityPos,0.75F, 0.75F, 0.0625F);
    };
    
    
    if (!FreeFrameEntity.canBePlaced(level, spawnAABB, clickedFace)) {
      return InteractionResult.FAIL;
    } else {
      ItemStack item = context.getItemInHand();
      if (level instanceof ServerLevel serverLevel) {
        if (!serverLevel.getEntitiesOfClass(FreeFrameEntity.class, spawnAABB).isEmpty()) {
          return InteractionResult.FAIL;
        }
        
        Consumer<FreeFrameEntity> entityCallback = EntityType.createDefaultStackConfig(serverLevel, item, context.getPlayer());
        
        FreeFrameEntity cushion =  EntityTypeRegistry.FREE_FRAME_ENTITY.get().create(serverLevel, entityCallback, blockPos, MobSpawnType.SPAWN_EGG, true, true);
        if (cushion == null) {
          return InteractionResult.FAIL;
        }
        
        cushion.moveTo(entityPos);
        cushion.setDirection(placeContext.getClickedFace());
        
        
        serverLevel.addFreshEntity(cushion);
        
        level.playSound(null, cushion.getX(), cushion.getY(), cushion.getZ(), SoundEvents.ITEM_FRAME_PLACE, SoundSource.BLOCKS, 0.75f, 0.8f);
        cushion.gameEvent(GameEvent.ENTITY_PLACE, context.getPlayer());
        item.consume(1, placeContext.getPlayer());
        
      }
      return InteractionResult.SUCCESS;
    }
    
  }
  
  private static UseOnContext recalculateContextForSpecialCollisionShapes(final UseOnContext context) {
    Player player = context.getPlayer();
    if (player == null) {
      return context;
    } else {
      Level level = context.getLevel();
      BlockPos clickedPos = context.getClickedPos();
      BlockState clickedState = level.getBlockState(clickedPos);
      if (!clickedState.is(FreeFrameBlockTags.USES_SPECIAL_COLLISION_SHAPE)) {
        return context;
      } else {
        Vec3 rayFrom = player.getEyePosition();
        Vec3 ray = context.getClickLocation().subtract(rayFrom);
        Vec3 rayTo = context.getClickLocation().add(ray.normalize().scale(0.001));
        BlockHitResult collisionHitResult = clickedState.getCollisionShape(level, clickedPos).clip(rayFrom, rayTo, clickedPos);
        return collisionHitResult == null ? context : new UseOnContext(player, context.getHand(), collisionHitResult);
      }
    }
  }
}
