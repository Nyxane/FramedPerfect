package dev.nyxane.framedperfect.client.render;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.nyxane.framedperfect.common.entities.FreeFrameEntity;
import net.minecraft.MethodsReturnNonnullByDefault;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.ModelManager;
import net.minecraft.client.resources.model.ModelResourceLocation;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MapItem;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.phys.Vec3;

import javax.annotation.ParametersAreNonnullByDefault;

@MethodsReturnNonnullByDefault
@ParametersAreNonnullByDefault
public class FreeFrameRenderer<T extends FreeFrameEntity> extends ItemFrameRenderer<T> {
  private static final ModelResourceLocation FRAME_LOCATION = ModelResourceLocation.vanilla("item_frame", "map=false");
  private static final ModelResourceLocation MAP_FRAME_LOCATION = ModelResourceLocation.vanilla("item_frame", "map=true");
  public static final int BRIGHT_MAP_LIGHT_ADJUSTMENT = 30;
  private final ItemRenderer itemRenderer;
  private final BlockRenderDispatcher blockRenderer;
  
  public FreeFrameRenderer(EntityRendererProvider.Context context) {
    super(context);
    this.itemRenderer = context.getItemRenderer();
    this.blockRenderer = context.getBlockRenderDispatcher();
  }
  
  @Override
  protected int getBlockLightLevel(T entity, BlockPos pos) {
    return super.getBlockLightLevel(entity, pos);
  }
  
  @Override
  public void render(T entity, float entityYaw, float partialTicks, PoseStack poseStack, MultiBufferSource buffer, int packedLight) {
    super.render(entity, entityYaw, partialTicks, poseStack, buffer, packedLight);
    
    poseStack.pushPose();

    Vec3 vec3 = this.getRenderOffset(entity, partialTicks);
    poseStack.translate(-vec3.x(), -vec3.y(), -vec3.z());
    poseStack.mulPose(Axis.XP.rotationDegrees(entity.getXRot()));
    poseStack.mulPose(Axis.YP.rotationDegrees(180.0F - entity.getYRot()));


    boolean flag = entity.isInvisible();
    ItemStack item = entity.getItem();

    if (!flag) {
      ModelManager modelManager = this.blockRenderer.getBlockModelShaper().getModelManager();
      ModelResourceLocation modelResourceLocation = this.getFrameModelResourceLoc(entity, item);
      poseStack.pushPose();
      poseStack.translate(-0.5f, -0.5f, -(1.0f - 0.03125));
      this.blockRenderer.getModelRenderer().renderModel(
        poseStack.last(),
        buffer.getBuffer(Sheets.solidBlockSheet()),
        null,
        modelManager.getModel(modelResourceLocation),
        1.0f,
        1.0f,
        1.0f,
        packedLight,
        OverlayTexture.NO_OVERLAY
      );
      poseStack.popPose();
    }

    if (!item.isEmpty()) {
      MapItemSavedData mapitemsaveddata = MapItem.getSavedData(item, entity.level());
      if (flag) {
        poseStack.translate(0.0F, 0.0F, +0.03125);
      } else {
        poseStack.translate(0.0F, 0.0F, -0.03125);
      }

      int j = mapitemsaveddata != null ? entity.getRotation() % 4 * 2 : entity.getRotation();
      poseStack.mulPose(Axis.ZP.rotationDegrees((float)j * 360.0F / 8.0F));

      if (!net.neoforged.neoforge.common.NeoForge.EVENT_BUS.post(new net.neoforged.neoforge.client.event.RenderItemInFrameEvent(entity, this, poseStack, buffer, packedLight)).isCanceled()) {
        if (mapitemsaveddata != null) {
          poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
          float f = 0.0078125F;
          poseStack.scale(0.0078125F, 0.0078125F, 0.0078125F);
          poseStack.translate(-64.0F, -64.0F, 0.0F);
          poseStack.translate(0.0F, 0.0F, -1.0F);
          if (mapitemsaveddata != null) {
            int i = this.getLightVal(entity, LightTexture.FULL_BRIGHT - BRIGHT_MAP_LIGHT_ADJUSTMENT, packedLight);
            Minecraft.getInstance().gameRenderer.getMapRenderer().render(poseStack, buffer, entity.getFramedMapId(item), mapitemsaveddata, true, i);
          }
        } else {
          int k = this.getLightVal(entity, LightTexture.FULL_BRIGHT, packedLight);
          poseStack.scale(0.5F, 0.5F, 0.5F);
          this.itemRenderer.renderStatic(item, ItemDisplayContext.FIXED, k, OverlayTexture.NO_OVERLAY, poseStack, buffer, entity.level(), entity.getId());
        }
      }
    }

    poseStack.popPose();
  }
  
  private int getLightVal(T itemFrame, int glowLightVal, int regularLightVal) {
    return itemFrame.getType() == EntityType.GLOW_ITEM_FRAME ? glowLightVal : regularLightVal;
  }
  
  private ModelResourceLocation getFrameModelResourceLoc(T entity, ItemStack item) {
    if (item.getItem() instanceof MapItem) {
      return MAP_FRAME_LOCATION;
    } else {
      return FRAME_LOCATION;
    }
  }
  
  @Override
  public ResourceLocation getTextureLocation(FreeFrameEntity freeFrameEntity) {
    return TextureAtlas.LOCATION_BLOCKS;
  }
  
  @Override
  protected boolean shouldShowName(T entity) {
    if (Minecraft.renderNames()
      && !entity.getItem().isEmpty()
      && entity.getItem().has(DataComponents.CUSTOM_NAME)
      && this.entityRenderDispatcher.crosshairPickEntity == entity) {
      double d0 = this.entityRenderDispatcher.distanceToSqr(entity);
      float f = entity.isDiscrete() ? 32.0F : 64.0F;
      return d0 < (double)(f * f);
    } else {
      return false;
    }
  }
  
  @Override
  protected void renderNameTag(T entity, Component displayName, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, float partialTick) {
    super.renderNameTag(entity, entity.getItem().getHoverName(), poseStack, bufferSource, packedLight, partialTick);
  }
  
  @Override
  public Vec3 getRenderOffset(T entity, float partialTicks) {
    return new Vec3(((float)entity.getDirection().getStepX() * 0.3F), -0.25F, ((float)entity.getDirection().getStepZ() * 0.3F));
  }
}
