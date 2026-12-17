package util;

import javax.sound.sampled.*;
import java.io.BufferedInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;

/**
 * Mengelola musik latar berulang dan efek suara menggunakan Java Sound API.
 */
public class AudioManager {
    private static AudioManager instance;

    private final Map<String, Clip> bgmClips = new HashMap<>();
    private Clip activeBgm;
    private String activeBgmKey;
    private float volume = 0.7f; // 0.0 hingga 1.0
    private boolean muted = false;

    private AudioManager() {
    }

    public static synchronized AudioManager getInstance() {
        if (instance == null) {
            instance = new AudioManager();
        }
        return instance;
    }

    private AudioInputStream openStream(String fileName) throws UnsupportedAudioFileException, IOException {
        InputStream cp = AudioManager.class.getResourceAsStream("/assets/audio/" + fileName);
        if (cp != null) {
            return AudioSystem.getAudioInputStream(new BufferedInputStream(cp));
        }
        File[] files = {
                new File("src/assets/audio/" + fileName),
                new File("assets/audio/" + fileName)
        };
        for (File f : files) {
            if (f.exists()) {
                return AudioSystem.getAudioInputStream(f);
            }
        }
        return null;
    }

    public synchronized void playBgm(String key) {
        if (key.equals(activeBgmKey) && activeBgm != null && activeBgm.isRunning()) {
            return;
        }
        stopBgm();
        activeBgmKey = key;
        try {
            Clip clip = bgmClips.get(key);
            if (clip == null) {
                try (AudioInputStream ais = openStream(key + ".wav")) {
                    if (ais == null) {
                        return;
                    }
                    clip = AudioSystem.getClip();
                    clip.open(ais);
                    bgmClips.put(key, clip);
                }
            }
            activeBgm = clip;
            applyVolume(activeBgm);
            if (!muted) {
                activeBgm.setFramePosition(0);
                activeBgm.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } catch (Exception ignored) {
        }
    }

    public synchronized void stopBgm() {
        if (activeBgm != null && activeBgm.isRunning()) {
            activeBgm.stop();
        }
        activeBgmKey = null;
    }

    public void playSfx(String key) {
        if (muted || volume <= 0.01f) {
            return;
        }
        new Thread(() -> {
            try (AudioInputStream ais = openStream(key + ".wav")) {
                if (ais == null) {
                    return;
                }
                Clip clip = AudioSystem.getClip();
                clip.open(ais);
                applyVolume(clip);
                clip.addLineListener(ev -> {
                    if (ev.getType() == LineEvent.Type.STOP) {
                        clip.close();
                    }
                });
                clip.start();
            } catch (Exception ignored) {
            }
        }, "sfx-" + key).start();
    }

    public synchronized void setVolume(float vol) {
        this.volume = Math.max(0.0f, Math.min(1.0f, vol));
        if (activeBgm != null) {
            applyVolume(activeBgm);
        }
    }

    public float getVolume() {
        return volume;
    }

    public synchronized void setMuted(boolean muted) {
        this.muted = muted;
        if (activeBgm != null) {
            if (muted) {
                if (activeBgm.isRunning()) {
                    activeBgm.stop();
                }
            } else {
                applyVolume(activeBgm);
                activeBgm.loop(Clip.LOOP_CONTINUOUSLY);
            }
        }
    }

    public boolean isMuted() {
        return muted;
    }

    private void applyVolume(Clip clip) {
        if (clip == null || !clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        float effective = muted ? 0.0f : volume;
        if (effective <= 0.001f) {
            gain.setValue(gain.getMinimum());
        } else {
            float dB = (float) (20.0 * Math.log10(effective));
            dB = Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), dB));
            gain.setValue(dB);
        }
    }
}
