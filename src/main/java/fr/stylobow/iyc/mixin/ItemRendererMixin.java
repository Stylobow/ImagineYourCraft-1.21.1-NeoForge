package fr.stylobow.iyc.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import fr.stylobow.iyc.client.renderer.TintedVertexConsumer;
import fr.stylobow.iyc.component.ModDataComponents;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ItemRenderer.class)
public class ItemRendererMixin {

    @Redirect(
            method = "render(Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;ZLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IILnet/minecraft/client/resources/model/BakedModel;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/renderer/entity/ItemRenderer;renderModelLists(Lnet/minecraft/client/resources/model/BakedModel;Lnet/minecraft/world/item/ItemStack;IILcom/mojang/blaze3d/vertex/PoseStack;Lcom/mojang/blaze3d/vertex/VertexConsumer;)V"
            )
    )
    private void iyc$wrapVertexConsumerForCustomColor(
            ItemRenderer instance,
            BakedModel model,
            ItemStack stack,
            int combinedLight,
            int combinedOverlay,
            PoseStack poseStack,
            VertexConsumer buffer
    ) {
        if (!stack.isEmpty()) {
            Integer customColor = stack.get(ModDataComponents.COLOR.get());
            if (customColor != null) {
                int argb = (customColor & 0xFF000000) == 0 ? (customColor | 0xFF000000) : customColor;
                buffer = new TintedVertexConsumer(buffer, argb);
            }
        }
        instance.renderModelLists(model, stack, combinedLight, combinedOverlay, poseStack, buffer);
    }
}
