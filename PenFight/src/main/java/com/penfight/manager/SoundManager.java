package com.penfight.manager;

import com.penfight.core.GameEventListener;
import com.penfight.core.GameResult;
import com.penfight.core.GameSettings;
import com.penfight.model.Player;
import com.penfight.model.Vector2D;
import com.penfight.physics.Shot;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioSystem;
import javax.sound.sampled.Clip;
import javax.sound.sampled.FloatControl;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleUnaryOperator;

/**
 * Sound effects and background music. All sounds are generated in code
 * (no audio files needed). If the computer has no audio device the game
 * simply stays silent.
 */
public class SoundManager implements GameEventListener {

    private static final float SAMPLE_RATE = 44100f;
    private static final double MUSIC_VOLUME_FACTOR = 0.35;

    private final GameSettings settings;
    private final List<Clip> allClips = new ArrayList<>();
    private Clip hit;
    private Clip dash;
    private Clip respawn;
    private Clip beep;
    private Clip go;
    private Clip win;
    private Clip timeout;
    private Clip music;

    public SoundManager(GameSettings settings) {
        this.settings = settings;
        try {
            hit = createClip(tone(0.18, t -> 150 - 90 * t, 14));
            dash = createClip(tone(0.16, t -> 350 + 2600 * t, 9));
            respawn = createClip(melody(new double[]{392, 523, 659}, 0.09));
            beep = createClip(tone(0.12, t -> 760, 6));
            go = createClip(tone(0.30, t -> 1180, 5));
            win = createClip(melody(new double[]{523, 659, 784, 1047}, 0.16));
            timeout = createClip(melody(new double[]{330, 262}, 0.16));
            music = createClip(buildMusic());
        } catch (Exception | LinkageError e) {
            // No audio device (for example on a server): stay silent.
            hit = dash = respawn = beep = go = win = timeout = music = null;
        }
        applySettings();
    }

    // ---------- public API ----------

    public void playHit()     { play(hit); }
    public void playDash()    { play(dash); }
    public void playRespawn() { play(respawn); }
    public void playBeep()    { play(beep); }
    public void playGo()      { play(go); }
    public void playWin()     { play(win); }
    public void playTimeout() { play(timeout); }

    /** Call after the user changes sound, music or volume settings. */
    public void applySettings() {
        if (music == null) {
            return;
        }
        setGain(music, settings.getVolume() * MUSIC_VOLUME_FACTOR);
        if (settings.isMusicOn()) {
            if (!music.isRunning()) {
                music.loop(Clip.LOOP_CONTINUOUSLY);
            }
        } else {
            music.stop();
        }
    }

    public void dispose() {
        for (Clip clip : allClips) {
            clip.stop();
            clip.close();
        }
        allClips.clear();
    }

    // ---------- GameEventListener ----------

    @Override public void onCountdownTick(int secondsLeft) { playBeep(); }
    @Override public void onMatchStart()                    { playGo(); }
    @Override public void onShot(Player player, Shot shot)  { playDash(); }
    @Override public void onTurnTick(int secondsLeft)       { playBeep(); }
    @Override public void onTurnTimeout(Player player)      { playTimeout(); }
    @Override public void onCollision(Player a, Player b, Vector2D point, double impact) { playHit(); }
    @Override public void onPenOut(Player p, Vector2D at)   { playRespawn(); }
    @Override public void onMatchEnd(GameResult result)     { playWin(); }

    // ---------- helpers ----------

    private void play(Clip clip) {
        if (clip == null || !settings.isSoundOn()) {
            return;
        }
        setGain(clip, settings.getVolume());
        clip.stop();
        clip.setFramePosition(0);
        clip.start();
    }

    private static void setGain(Clip clip, double linearVolume) {
        if (!clip.isControlSupported(FloatControl.Type.MASTER_GAIN)) {
            return;
        }
        FloatControl gain = (FloatControl) clip.getControl(FloatControl.Type.MASTER_GAIN);
        double decibels = 20 * Math.log10(Math.max(linearVolume, 0.0001));
        gain.setValue((float) Math.max(gain.getMinimum(), Math.min(gain.getMaximum(), decibels)));
    }

    private Clip createClip(short[] samples) throws Exception {
        byte[] bytes = new byte[samples.length * 2];
        for (int i = 0; i < samples.length; i++) {          // 16-bit little endian
            bytes[2 * i] = (byte) (samples[i] & 0xFF);
            bytes[2 * i + 1] = (byte) ((samples[i] >> 8) & 0xFF);
        }
        AudioFormat format = new AudioFormat(SAMPLE_RATE, 16, 1, true, false);
        Clip clip = AudioSystem.getClip();
        clip.open(format, bytes, 0, bytes.length);
        allClips.add(clip);
        return clip;
    }

    /** One sine tone whose pitch follows freqAt(t) and fades out with the given decay. */
    private static short[] tone(double seconds, DoubleUnaryOperator freqAt, double decay) {
        int count = (int) (seconds * SAMPLE_RATE);
        short[] out = new short[count];
        double phase = 0;
        for (int i = 0; i < count; i++) {
            double t = i / (double) SAMPLE_RATE;
            phase += 2 * Math.PI * freqAt.applyAsDouble(t) / SAMPLE_RATE;
            double envelope = Math.exp(-decay * t) * Math.min(1.0, t * 300);
            out[i] = (short) (Math.sin(phase) * envelope * 0.6 * Short.MAX_VALUE);
        }
        return out;
    }

    /** Several notes one after the other. */
    private static short[] melody(double[] frequencies, double secondsPerNote) {
        List<short[]> parts = new ArrayList<>();
        int total = 0;
        for (double frequency : frequencies) {
            short[] note = tone(secondsPerNote * 1.6, t -> frequency, 6);
            short[] trimmed = new short[(int) (secondsPerNote * SAMPLE_RATE)];
            System.arraycopy(note, 0, trimmed, 0, Math.min(note.length, trimmed.length));
            parts.add(trimmed);
            total += trimmed.length;
        }
        short[] out = new short[total];
        int position = 0;
        for (short[] part : parts) {
            System.arraycopy(part, 0, out, position, part.length);
            position += part.length;
        }
        return out;
    }

    /** A short looping tune: pentatonic arpeggio over a slow bass note. */
    private static short[] buildMusic() {
        double[] scale = {262, 294, 330, 392, 440, 523, 440, 392};
        double[] bass = {131, 131, 98, 98};
        double noteSeconds = 0.25;
        int notes = 16;
        short[] out = new short[(int) (notes * noteSeconds * SAMPLE_RATE)];
        for (int n = 0; n < notes; n++) {
            double melodyFrequency = scale[(n * 3) % scale.length];
            double bassFrequency = bass[(n / 4) % bass.length];
            short[] melodyNote = tone(noteSeconds, t -> melodyFrequency, 7);
            short[] bassNote = tone(noteSeconds, t -> bassFrequency, 3);
            int offset = (int) (n * noteSeconds * SAMPLE_RATE);
            for (int i = 0; i < melodyNote.length && offset + i < out.length; i++) {
                out[offset + i] = (short) (melodyNote[i] * 0.5 + bassNote[i] * 0.5);
            }
        }
        return out;
    }
}
