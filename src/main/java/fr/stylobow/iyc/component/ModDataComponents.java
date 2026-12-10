package fr.stylobow.iyc.component;

import com.mojang.serialization.Codec;
import fr.stylobow.iyc.ImagineYourCraft;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENT_TYPES =
            DeferredRegister.createDataComponents(ImagineYourCraft.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Integer>> COLOR =
            DATA_COMPONENT_TYPES.registerComponentType("color", builder -> builder
                    .persistent(Codec.INT)
                    .networkSynchronized(ByteBufCodecs.INT));

    public static void register(IEventBus eventBus) {
        DATA_COMPONENT_TYPES.register(eventBus);
    }
}
