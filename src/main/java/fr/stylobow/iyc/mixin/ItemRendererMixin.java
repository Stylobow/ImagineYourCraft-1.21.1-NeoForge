package fr.stylobow.iyc.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.stylobow.iyc.component.ModDataComponents;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

import java.util.List;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @ModifyVariable(
            method = "renderQuadList",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/util/FastColor$ARGB32;alpha(I)I"
            ),
            index = 11
    )
    private int iyc$applyCustomColor(
            int originalColor,
            PoseStack poseStack,
            VertexConsumer buffer,
            List<BakedQuad> quads,
            ItemStack itemStack,
            int combinedLight,
            int combinedOverlay
    ) {
        if (!itemStack.isEmpty()) {
            Integer customColor = itemStack.get(ModDataComponents.COLOR.get());
            if (customColor != null) {
                return (customColor & 0xFF000000) == 0 ? (customColor | 0xFF000000) : customColor;
            }
        }
        return originalColor;
    }
}
