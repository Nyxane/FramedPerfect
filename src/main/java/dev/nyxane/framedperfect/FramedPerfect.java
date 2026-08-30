package dev.nyxane.framedperfect;

import com.mojang.logging.LogUtils;
import dev.nyxane.framedperfect.common.registrar.CreativeModeTabRegistry;
import dev.nyxane.framedperfect.common.registrar.EntityTypeRegistry;
import dev.nyxane.framedperfect.common.registrar.ItemRegistry;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.slf4j.Logger;

@Mod(FramedPerfect.MODID)
public class FramedPerfect {
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final String MODID = "framedperfect";

    public FramedPerfect(IEventBus modEventBus) {
        ItemRegistry.ITEMS.register(modEventBus);
        EntityTypeRegistry.ENTITY_TYPES.register(modEventBus);
        CreativeModeTabRegistry.CREATIVE_MODE_TABS.register(modEventBus);
    }
}
