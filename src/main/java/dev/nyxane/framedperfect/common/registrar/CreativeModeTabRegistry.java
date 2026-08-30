package dev.nyxane.framedperfect.common.registrar;

import dev.nyxane.framedperfect.FramedPerfect;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreativeModeTabRegistry {
  public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, FramedPerfect.MODID);
  
  
  public static final DeferredHolder<CreativeModeTab, CreativeModeTab> FRAMED_PERFECT_TAB = CREATIVE_MODE_TABS.register(FramedPerfect.MODID, () -> CreativeModeTab.builder()
    .title(Component.translatable("itemGroup." + FramedPerfect.MODID))
    .icon(() -> ItemRegistry.FREE_ITEM_FRAME.get().getDefaultInstance())
    .displayItems(ItemRegistry.ITEMS.getEntries())
    .build());
}
