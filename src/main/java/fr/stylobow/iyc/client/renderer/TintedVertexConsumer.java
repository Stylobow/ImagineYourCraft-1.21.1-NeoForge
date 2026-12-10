package fr.stylobow.iyc.client.renderer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.util.FastColor;
import org.joml.Matrix3f;
import org.joml.Vector3f;

import java.nio.ByteBuffer;

public class TintedVertexConsumer implements VertexConsumer {
    private final VertexConsumer delegate;
    private final int tintA;
    private final int tintR;
    private final int tintG;
    private final int tintB;

    public TintedVertexConsumer(VertexConsumer delegate, int argb) {
        this.delegate = delegate;
        this.tintA = FastColor.ARGB32.alpha(argb);
        this.tintR = FastColor.ARGB32.red(argb);
        this.tintG = FastColor.ARGB32.green(argb);
        this.tintB = FastColor.ARGB32.blue(argb);
    }

    @Override
    public VertexConsumer addVertex(float x, float y, float z) {
        this.delegate.addVertex(x, y, z);
        return this;
    }

    @Override
    public VertexConsumer setColor(int red, int green, int blue, int alpha) {
        this.delegate.setColor(
                (red * this.tintR) / 255,
                (green * this.tintG) / 255,
                (blue * this.tintB) / 255,
                (alpha * this.tintA) / 255
        );
        return this;
    }

    @Override
    public VertexConsumer setUv(float u, float v) {
        this.delegate.setUv(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv1(int u, int v) {
        this.delegate.setUv1(u, v);
        return this;
    }

    @Override
    public VertexConsumer setUv2(int u, int v) {
        this.delegate.setUv2(u, v);
        return this;
    }

    @Override
    public VertexConsumer setNormal(float normalX, float normalY, float normalZ) {
        this.delegate.setNormal(normalX, normalY, normalZ);
        return this;
    }

    @Override
    public void putBulkData(
            PoseStack.Pose pose,
            BakedQuad quad,
            float[] brightness,
            float red,
            float green,
            float blue,
            float alpha,
            int[] lightmap,
            int packedOverlay,
            boolean readAlpha
    ) {
        this.delegate.putBulkData(
                pose,
                quad,
                brightness,
                red * (this.tintR / 255.0F),
                green * (this.tintG / 255.0F),
                blue * (this.tintB / 255.0F),
                alpha * (this.tintA / 255.0F),
                lightmap,
                packedOverlay,
                readAlpha
        );
    }

    @Override
    public VertexConsumer misc(VertexFormatElement element, int... rawData) {
        this.delegate.misc(element, rawData);
        return this;
    }

    @Override
    public int applyBakedLighting(int packedLight, ByteBuffer data) {
        return this.delegate.applyBakedLighting(packedLight, data);
    }

    @Override
    public void applyBakedNormals(Vector3f generated, ByteBuffer data, Matrix3f normalTransform) {
        this.delegate.applyBakedNormals(generated, data, normalTransform);
    }
}
