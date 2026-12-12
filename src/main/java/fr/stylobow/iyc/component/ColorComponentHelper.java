package fr.stylobow.iyc.component;

import net.minecraft.core.component.DataComponentType;
import net.minecraft.world.item.ItemStack;

public class ColorComponentHelper {

    public static void applyColor(ItemStack stack, int color) {
        if (stack == null || stack.isEmpty()) {
            return;
        }
        DataComponentType<Integer> type = ModDataComponents.COLOR.get();
        int argb = (color & 0xFF000000) == 0 ? (color | 0xFF000000) : color;
        stack.set(type, argb);
    }
}