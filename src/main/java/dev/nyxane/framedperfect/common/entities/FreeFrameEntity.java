package dev.nyxane.framedperfect.common.entities;

import dev.nyxane.framedperfect.common.registrar.EntityTypeRegistry;
import dev.nyxane.framedperfect.common.registrar.ItemRegistry;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundAddEntityPacket;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.decoration.ItemFrame;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.jetbrains.annotations.Nullable;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class FreeFrameEntity extends ItemFrame {
  
  public FreeFrameEntity(EntityType<? extends FreeFrameEntity> entityType, Level level) {
    super(entityType, level);
    this.dropChance = 1.0f;
  }
  
  public FreeFrameEntity(Level level, BlockPos pos, Direction facing) {
    this(EntityTypeRegistry.FREE_FRAME_ENTITY.get(), level, pos, facing);
  }
  
  public FreeFrameEntity(EntityType<? extends FreeFrameEntity> entityType, Level level, BlockPos pos, Direction facing) {
    super(entityType, level, pos, facing);
  }
  

  
  @Override
  public void setDirection(Direction facingDir) {
    this.direction = facingDir;
    
    if (facingDir.getAxis().isHorizontal()) {
      this.setXRot(0.0f);
      this.setYRot((float) (this.direction.get2DDataValue() * 90));
    } else {
      this.setXRot((float)(-90 * facingDir.getAxisDirection().getStep()));
      this.setYRot(0.0F);
    }
    
    this.xRotO = this.getXRot();
    this.yRotO = this.getYRot();
    this.recalculateBoundingBox();
  }
  
  @Override
  protected AABB calculateBoundingBox(BlockPos pos, Direction direction) {
    Direction.Axis axis = this.direction.getAxis();
    
    double d0 = axis == Direction.Axis.X ? (double)0.0625F : (double)0.75F;
    double d1 = axis == Direction.Axis.Y ? (double)0.0625F : (double)0.75F;
    double d2 = axis == Direction.Axis.Z ? (double)0.0625F : (double)0.75F;
    return AABB.ofSize(this.position(), d0, d1, d2);
  }
  
  public static boolean canBePlaced(final Level level, final AABB bounding, final Direction facing) {
    boolean secA = wouldSurviveAt(level, bounding, facing);
    boolean secB = !isAnchorBuried(level, bounding, facing);
    return secA && secB;
  }
  
  public static boolean wouldSurviveAt(final Level level, final AABB bounding, final Direction facing) {
    boolean secA = hasAnchorBelow(level, bounding, facing);
    boolean secB = !isCoveredBySuffocatingBlocks(level, bounding);
    return secA && secB;
  }
  
  private static boolean hasAnchorBelow(final Level level, final AABB bounding, final Direction facing) {
    
    AABB finalAnchorBox = bounding.move(facing.step().mul(-0.0625f)).deflate(1.0E-7f);
    
    return BlockPos.betweenClosedStream(finalAnchorBox).anyMatch((pos) -> {
      VoxelShape shape = level.getBlockState(pos).getShape(level, pos);
      return !shape.isEmpty() && shape.bounds().move(pos).intersects(finalAnchorBox);
    });
  }
  
  private static boolean isAnchorBuried(final Level level, final AABB boundingBox, final Direction facing) {
    AABB restingSlice = boundingBox.move(facing.step().mul(-0.015625F)).deflate(1.0E-7f);

    VoxelShape exposedSurface = Shapes.create(restingSlice);
    
    for(VoxelShape collider : level.getBlockCollisions(null, restingSlice)) {
      exposedSurface = Shapes.join(exposedSurface, collider, BooleanOp.ONLY_FIRST);
      if (exposedSurface.isEmpty()) {
        return true;
      }
    }
    
    return false;
  }
  
  private static boolean isCoveredBySuffocatingBlocks(final Level level, final AABB boundingBox) {
    BlockPos min = BlockPos.containing(Math.nextUp(boundingBox.minX), Math.nextUp(boundingBox.minY), Math.nextUp(boundingBox.minZ));
    BlockPos max = BlockPos.containing(Math.nextDown(boundingBox.maxX), Math.nextDown(boundingBox.maxY), Math.nextDown(boundingBox.maxZ));
    for(BlockPos blockPos : BlockPos.betweenClosed(min, max)) {
      if (!level.getBlockState(blockPos).isSuffocating(level, blockPos)) {
        return false;
      }
    }
    
    return true;
  }
  
  @Override
  public boolean survives() {
    if (this.fixed) {
      return true;
    } else {
      return wouldSurviveAt(this.level(), this.getBoundingBox(), this.direction);
    }
  }
  
  @Override
  public SoundEvent getBreakSound() {
    return SoundEvents.ITEM_FRAME_BREAK;
  }
  
  @Override
  public void playPlacementSound() {
    this.playSound(this.getPlaceSound(), 1.0F, 1.0F);
  }
  
  @Override
  public SoundEvent getPlaceSound() {
    return SoundEvents.ITEM_FRAME_PLACE;
  }
  
  @Override
  public ItemStack getItem() {
    return this.getEntityData().get(DATA_ITEM);
  }
  
  @Override
  public void setItem(ItemStack stack) {
    this.setItem(stack, true);
  }
  
  @Override
  public void setItem(ItemStack stack, boolean updateNeighbours) {
    if (!stack.isEmpty()) {
      stack = stack.copyWithCount(1);
    }
    
    this.onItemChanged(stack);
    this.getEntityData().set(DATA_ITEM, stack);
    if (!stack.isEmpty()) {
      this.playSound(this.getAddItemSound(), 1.0F, 1.0F);
    }
    
    if (updateNeighbours && this.pos != null) {
      this.level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
    }
    
  }
  
  private void onItemChanged(ItemStack item) {
    if (!item.isEmpty() && item.getEntityRepresentation() instanceof FreeFrameEntity frameEntity && frameEntity != this) {
      item.setEntityRepresentation(this);
    }
    this.recalculateBoundingBox();
  }
  
  @Override
  public int getRotation() {
    return this.getEntityData().get(DATA_ROTATION);
  }
  
  @Override
  public void setRotation(int rotation) {
    this.setRotation(rotation, true);
  }
  
  private void setRotation(int rotation, boolean updateNeighbours) {
    this.getEntityData().set(DATA_ROTATION, rotation % 8);
    if (updateNeighbours && this.pos != null) {
      this.level().updateNeighbourForOutputSignal(this.pos, Blocks.AIR);
    }
    
  }
  
  @Override
  public SoundEvent getAddItemSound() {
    return SoundEvents.ITEM_FRAME_ADD_ITEM;
  }
  
  @Override
  protected ItemStack getFrameItemStack() {
    return new ItemStack(ItemRegistry.FREE_ITEM_FRAME.get());
  }
  
  @Override
  public @Nullable MapId getFramedMapId(ItemStack stack) {
    return stack.get(DataComponents.MAP_ID);
  }
  
  @Override
  public boolean hasFramedMap() {
    return this.getItem().has(DataComponents.MAP_ID);
  }
  

  private void removeFramedMap(ItemStack stack) {
    MapId mapid = this.getFramedMapId(stack);
    if (mapid != null) {
      MapItemSavedData mapitemsaveddata = MapItem.getSavedData(stack, this.level());
      if (mapitemsaveddata != null) {
        mapitemsaveddata.removedFromFrame(this.pos, this.getId());
        mapitemsaveddata.setDirty(true);
      }
    }
    
    stack.setEntityRepresentation(null);
  }
  
  
  @Override
  public void dropItem(@Nullable Entity entity) {
    this.playSound(this.getBreakSound());
    this.dropItem(entity, true);
    this.gameEvent(GameEvent.BLOCK_CHANGE, entity);
  }
  
  private void dropItem(@Nullable Entity entity, boolean dropSelf) {
    if (!this.fixed) {
      ItemStack item = this.getItem();
      this.setItem(ItemStack.EMPTY);
      if (!this.level().getGameRules().getBoolean(GameRules.RULE_DOENTITYDROPS)) {
        if (entity == null) {
          this.removeFramedMap(item);
        }
      } else {
        if (entity instanceof Player player) {
          if (player.hasInfiniteMaterials()) {
            this.removeFramedMap(item);
            return;
          }
        }
        
        if (dropSelf) {
          this.spawnAtLocation(this.getFrameItemStack());
        }
        
        if (!item.isEmpty()) {
          item = item.copy();
          this.removeFramedMap(item);
          if (this.random.nextFloat() < this.dropChance) {
            this.spawnAtLocation(item);
          }
        }
      }
    }
  }
  
  @Override
  public void onSyncedDataUpdated(EntityDataAccessor<?> key) {
    if (key.equals(DATA_ITEM)) {
      this.onItemChanged(this.getItem());
    }
    
  }
  
  @Override
  public SlotAccess getSlot(int slot) {
    return slot == 0 ? SlotAccess.of(this::getItem, this::setItem) : super.getSlot(slot);
  }
  
  @Override
  public void readAdditionalSaveData(CompoundTag compound) {
    super.readAdditionalSaveData(compound);
    ItemStack itemstack;
    if (compound.contains("Item", 10)) {
      CompoundTag compoundtag = compound.getCompound("Item");
      itemstack = (ItemStack)ItemStack.parse(this.registryAccess(), compoundtag).orElse(ItemStack.EMPTY);
    } else {
      itemstack = ItemStack.EMPTY;
    }
    
    ItemStack itemstack1 = this.getItem();
    if (!itemstack1.isEmpty() && !ItemStack.matches(itemstack, itemstack1)) {
      this.removeFramedMap(itemstack1);
    }
    
    this.setItem(itemstack, false);
    if (!itemstack.isEmpty()) {
      this.setRotation(compound.getByte("ItemRotation"), false);
      if (compound.contains("ItemDropChance", 99)) {
        this.dropChance = compound.getFloat("ItemDropChance");
      }
    }
    
    this.setDirection(Direction.from3DDataValue(compound.getByte("Facing")));
    this.setInvisible(compound.getBoolean("Invisible"));
    this.fixed = compound.getBoolean("Fixed");
  }
  
  @Override
  public void addAdditionalSaveData(CompoundTag compound) {
    super.addAdditionalSaveData(compound);
    if (!this.getItem().isEmpty()) {
      compound.put("Item", this.getItem().save(this.registryAccess()));
      compound.putByte("ItemRotation", (byte)this.getRotation());
      compound.putFloat("ItemDropChance", this.dropChance);
    }
    
    compound.putByte("Facing", (byte)this.direction.get3DDataValue());
    compound.putBoolean("Invisible", this.isInvisible());
    compound.putBoolean("Fixed", this.fixed);
  }
  
  @Override
  public InteractionResult interact(Player player, InteractionHand hand) {
    ItemStack itemstack = player.getItemInHand(hand);
    boolean flag = !this.getItem().isEmpty();
    boolean flag1 = !itemstack.isEmpty();
    if (this.fixed) {
      return InteractionResult.PASS;
    } else if (!this.level().isClientSide()) {
      if (!flag) {
        if (flag1 && !this.isRemoved()) {
          if (itemstack.is(Items.FILLED_MAP)) {
            MapItemSavedData mapitemsaveddata = MapItem.getSavedData(itemstack, this.level());
            if (mapitemsaveddata != null && mapitemsaveddata.isTrackedCountOverLimit(256)) {
              return InteractionResult.FAIL;
            }
          }
          
          this.setItem(itemstack);
          this.gameEvent(GameEvent.BLOCK_CHANGE, player);
          itemstack.consume(1, player);
        }
      } else {
        this.playSound(this.getRotateItemSound(), 1.0F, 1.0F);
        this.setRotation(this.getRotation() + 1);
        this.gameEvent(GameEvent.BLOCK_CHANGE, player);
      }
      
      return InteractionResult.CONSUME;
    } else {
      return !flag && !flag1 ? InteractionResult.PASS : InteractionResult.SUCCESS;
    }
  }
  
  @Override
  public int getAnalogOutput() {
    return this.getItem().isEmpty() ? 0 : this.getRotation() % 8 + 1;
  }
  
  @Override
  public SoundEvent getRotateItemSound() {
    return SoundEvents.ITEM_FRAME_ROTATE_ITEM;
  }
  
  @Override
  public ItemStack getPickResult() {
    ItemStack itemstack = this.getItem();
    return itemstack.isEmpty() ? this.getFrameItemStack() : itemstack.copy();
  }
  
  @Override
  public void recreateFromPacket(ClientboundAddEntityPacket packet) {
    super.recreateFromPacket(packet);
    this.setDirection(Direction.from3DDataValue(packet.getData()));
  }
  
  @Override
  public Packet<ClientGamePacketListener> getAddEntityPacket(ServerEntity entity) {
    return new ClientboundAddEntityPacket(this, entity, this.direction.get3DDataValue());
  }
  
  @Override
  public boolean shouldRenderAtSqrDistance(double distance) {
    double d0 = (double)16.0F;
    d0 *= (double)64.0F * getViewScale();
    return distance < d0 * d0;
  }
  
  @Override
  public void kill() {
    this.removeFramedMap(this.getItem());
    super.kill();
  }
  
  @Override
  public boolean hurt(DamageSource source, float amount) {
    if (!this.fixed) {
      if (this.isInvulnerableTo(source)) {
        return false;
      } else if (!source.is(DamageTypeTags.IS_EXPLOSION) && !this.getItem().isEmpty()) {
        if (!this.level().isClientSide()) {
          this.dropItem(source.getEntity(), false);
          this.gameEvent(GameEvent.BLOCK_CHANGE, source.getEntity());
          this.playSound(this.getRemoveItemSound(), 1.0F, 1.0F);
        }
        
        return true;
      } else {
        return super.hurt(source, amount);
      }
    } else {
      return !source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) && !source.isCreativePlayer() ? false : super.hurt(source, amount);
    }
  }
  
  @Override
  public SoundEvent getRemoveItemSound() {
    return SoundEvents.ITEM_FRAME_REMOVE_ITEM;
  }
  
}
