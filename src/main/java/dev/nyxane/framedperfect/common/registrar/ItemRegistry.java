package dev.nyxane.framedperfect.common.registrar;

import dev.nyxane.framedperfect.FramedPerfect;
import dev.nyxane.framedperfect.common.items.FreeFrameItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public  class ItemRegistry {
  public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(Registries.ITEM, FramedPerfect.MODID);
  
  public static final DeferredHolder<Item, FreeFrameItem> FREE_ITEM_FRAME = ITEMS.register("free_frame", () -> new FreeFrameItem(new Item.Properties()));
}
