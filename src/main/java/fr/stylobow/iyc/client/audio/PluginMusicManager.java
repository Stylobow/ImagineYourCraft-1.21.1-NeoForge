package fr.stylobow.iyc.client.audio;

import javazoom.jl.decoder.Bitstream;
import javazoom.jl.decoder.Decoder;
import javazoom.jl.decoder.Header;
import javazoom.jl.decoder.JavaLayerException;
import javazoom.jl.decoder.SampleBuffer;
import javazoom.jl.player.JavaSoundAudioDevice;
import net.minecraft.client.Minecraft;
import net.minecraft.sounds.SoundSource;

import javax.sound.sampled.FloatControl;
import javax.sound.sampled.SourceDataLine;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.net.HttpURLConnection;
import java.net.URI;
import java.net.URL;

public class PluginMusicManager {

    private static final Object LOCK = new Object();
    private static Thread playThread;
    private static volatile boolean stopRequested = false;
    private static volatile boolean paused = false;
    private static volatile float serverVolume = 1.0f;
    private static volatile long currentSessionId = 0;
    private static PauseableAudioDevice currentDevice;

    public static void play(String urlStr, float volume, boolean loop) {
        stop();
        final long sessionId;
        synchronized (LOCK) {
            stopRequested = false;
            paused = false;
            serverVolume = clamp01(volume);
            sessionId = ++currentSessionId;
        }

        playThread = new Thread(() -> {
            try {
                byte[] mp3Bytes = downloadBytes(urlStr);
                if (mp3Bytes == null || stopRequested || sessionId != currentSessionId) {
                    return;
                }

                do {
                    if (stopRequested || sessionId != currentSessionId) break;
                    playBuffer(mp3Bytes, sessionId);
                } while (loop && !stopRequested && sessionId == currentSessionId);
            } catch (Exception ignored) {
            } finally {
                synchronized (LOCK) {
                    if (sessionId == currentSessionId) {
                        currentDevice = null;
                    }
                }
            }
        }, "IYC-PluginMusic");

        playThread.setContextClassLoader(PluginMusicManager.class.getClassLoader());
        playThread.setDaemon(true);
        playThread.start();
    }

    public static void pause() {
        synchronized (LOCK) {
            if (!paused) {
                paused = true;
                if (currentDevice != null) {
                    currentDevice.pauseLine();
                }
            }
        }
    }

    public static void resume() {
        synchronized (LOCK) {
            if (paused) {
                paused = false;
                if (currentDevice != null) {
                    currentDevice.resumeLine();
                }
                LOCK.notifyAll();
            }
        }
    }

    public static void setVolume(float volume) {
        synchronized (LOCK) {
            serverVolume = clamp01(volume);
            if (currentDevice != null) {
                currentDevice.updateVolume(computeEffectiveVolume());
            }
        }
    }

    public static void stop() {
        synchronized (LOCK) {
            stopRequested = true;
            paused = false;
            currentSessionId++;
            if (currentDevice != null) {
                currentDevice.close();
                currentDevice = null;
            }
            if (playThread != null) {
                playThread.interrupt();
                playThread = null;
            }
            LOCK.notifyAll();
        }
    }

    private static void playBuffer(byte[] mp3Bytes, long sessionId) throws Exception {
        try (ByteArrayInputStream bais = new ByteArrayInputStream(mp3Bytes)) {
            Bitstream bitstream = new Bitstream(bais);
            Decoder decoder = new Decoder();
            PauseableAudioDevice device = new PauseableAudioDevice();
            device.open(decoder);
            device.updateVolume(computeEffectiveVolume());

            synchronized (LOCK) {
                if (stopRequested || sessionId != currentSessionId) {
                    device.close();
                    bitstream.close();
                    return;
                }
                currentDevice = device;
            }

            try {
                while (!stopRequested && sessionId == currentSessionId) {
                    synchronized (LOCK) {
                        while (paused && !stopRequested && sessionId == currentSessionId) {
                            LOCK.wait(50);
                        }
                    }
                    if (stopRequested || sessionId != currentSessionId) break;

                    Header header = bitstream.readFrame();
                    if (header == null) break;

                    SampleBuffer output = (SampleBuffer) decoder.decodeFrame(header, bitstream);
                    device.write(output.getBuffer(), 0, output.getBufferLength());
                    bitstream.closeFrame();
                }
                if (!stopRequested && sessionId == currentSessionId) {
                    device.flush();
                }
            } finally {
                device.close();
                bitstream.close();
            }
        }
    }

    private static byte[] downloadBytes(String urlStr) throws Exception {
        URL url = URI.create(urlStr).toURL();
        HttpURLConnection conn = (HttpURLConnection) url.openConnection();
        conn.setRequestProperty("User-Agent", "IYC-Mod/1.0");
        conn.setConnectTimeout(5000);
        conn.setReadTimeout(15000);

        try (InputStream in = conn.getInputStream();
             ByteArrayOutputStream out = new ByteArrayOutputStream()) {
            byte[] buf = new byte[8192];
            int len;
            while (!stopRequested && (len = in.read(buf)) != -1) {
                out.write(buf, 0, len);
            }
            return out.toByteArray();
        }
    }

    private static float computeEffectiveVolume() {
        Minecraft mc = Minecraft.getInstance();
        float master = mc.options.getSoundSourceVolume(SoundSource.MASTER);
        return clamp01(serverVolume * master);
    }

    private static float clamp01(float v) {
        return Math.max(0.0f, Math.min(1.0f, v));
    }

    private static class PauseableAudioDevice extends JavaSoundAudioDevice {
        private float volume = 1.0f;

        public void updateVolume(float vol) {
            this.volume = clamp01(vol);
            SourceDataLine source = getSourceLine();
            if (source != null && source.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
                FloatControl gain = (FloatControl) source.getControl(FloatControl.Type.MASTER_GAIN);
                float dB = (float) (Math.log(this.volume <= 0.0f ? 0.0001f : this.volume) / Math.log(10.0) * 20.0);
                gain.setValue(Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB)));
            }
        }

        public void pauseLine() {
            SourceDataLine source = getSourceLine();
            if (source != null && source.isRunning()) {
                source.stop();
            }
        }

        public void resumeLine() {
            SourceDataLine source = getSourceLine();
            if (source != null && !source.isRunning()) {
                source.start();
            }
        }

        @Override
        protected void createSource() throws JavaLayerException {
            super.createSource();
            updateVolume(this.volume);
        }

        private SourceDataLine getSourceLine() {
            try {
                Field sourceField = JavaSoundAudioDevice.class.getDeclaredField("source");
                sourceField.setAccessible(true);
                return (SourceDataLine) sourceField.get(this);
            } catch (Exception e) {
                return null;
            }
        }
    }
}
