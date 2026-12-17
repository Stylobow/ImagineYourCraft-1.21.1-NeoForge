package fr.stylobow.iyc.network;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.stylobow.iyc.overlay.PluginHudOverlay;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public record PluginHudPayload(String json) implements CustomPacketPayload {

    public static final Type<PluginHudPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("iyc", "hud"));

    public static final StreamCodec<FriendlyByteBuf, PluginHudPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public PluginHudPayload decode(FriendlyByteBuf buf) {
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return new PluginHudPayload(new String(bytes, StandardCharsets.UTF_8));
        }

        @Override
        public void encode(FriendlyByteBuf buf, PluginHudPayload value) {
            buf.writeBytes(value.json().getBytes(StandardCharsets.UTF_8));
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final PluginHudPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                JsonObject obj = JsonParser.parseString(payload.json()).getAsJsonObject();
                String action = obj.has("action") ? obj.get("action").getAsString().toLowerCase(Locale.ROOT) : "show";

                if ("hide".equals(action) || "clear".equals(action)) {
                    PluginHudOverlay.hide();
                    return;
                }

                List<String> left = readStringList(obj, "left");
                List<String> center = readStringList(obj, "center");
                List<String> right = readStringList(obj, "right");
                int bgColor = obj.has("bgColor") ? obj.get("bgColor").getAsInt() : 0x90000000;
                PluginHudOverlay.show(left, center, right, bgColor);
            } catch (Exception ignored) {
            }
        });
    }

    private static List<String> readStringList(JsonObject obj, String key) {
        List<String> list = new ArrayList<>();
        if (obj.has(key) && obj.get(key).isJsonArray()) {
            JsonArray array = obj.getAsJsonArray(key);
            for (JsonElement el : array) {
                if (el.isJsonPrimitive()) {
                    list.add(el.getAsString());
                }
            }
        }
        return list;
    }
}
