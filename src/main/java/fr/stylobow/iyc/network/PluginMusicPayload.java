package fr.stylobow.iyc.network;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import fr.stylobow.iyc.client.audio.PluginMusicManager;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

public record PluginMusicPayload(String json) implements CustomPacketPayload {

    public static final Type<PluginMusicPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath("iyc", "music"));

    public static final StreamCodec<FriendlyByteBuf, PluginMusicPayload> STREAM_CODEC = new StreamCodec<>() {
        @Override
        public PluginMusicPayload decode(FriendlyByteBuf buf) {
            byte[] bytes = new byte[buf.readableBytes()];
            buf.readBytes(bytes);
            return new PluginMusicPayload(new String(bytes, StandardCharsets.UTF_8));
        }

        @Override
        public void encode(FriendlyByteBuf buf, PluginMusicPayload value) {
            buf.writeBytes(value.json().getBytes(StandardCharsets.UTF_8));
        }
    };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final PluginMusicPayload payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            try {
                JsonObject obj = JsonParser.parseString(payload.json()).getAsJsonObject();
                String action = obj.has("action") ? obj.get("action").getAsString().toLowerCase(Locale.ROOT) : "";

                switch (action) {
                    case "play" -> {
                        if (obj.has("url")) {
                            String url = obj.get("url").getAsString();
                            float volume = obj.has("volume") ? obj.get("volume").getAsFloat() : 1.0f;
                            boolean loop = obj.has("loop") && obj.get("loop").getAsBoolean();
                            PluginMusicManager.play(url, volume, loop);
                        }
                    }
                    case "pause" -> PluginMusicManager.pause();
                    case "resume" -> PluginMusicManager.resume();
                    case "stop" -> PluginMusicManager.stop();
                    case "volume" -> {
                        if (obj.has("volume")) {
                            PluginMusicManager.setVolume(obj.get("volume").getAsFloat());
                        }
                    }
                }
            } catch (Exception ignored) {
            }
        });
    }
}
