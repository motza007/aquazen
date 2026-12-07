package com.pmdeveloper.aquazen;

import android.media.AudioAttributes;
import android.media.AudioFormat;
import android.media.AudioTrack;

/**
 * Zero-asset procedural soothing water drop & chord synthesizer using AudioTrack.
 */
public final class AquaSoundEngine {

    private boolean muted = false;

    public void setMuted(boolean muted) {
        this.muted = muted;
    }

    public boolean isMuted() {
        return muted;
    }

    public void playPourTone(int stepIndex) {
        if (muted) return;
        double baseFreq = 392.0 + (stepIndex % 6) * 58.0;
        playSineBurst(baseFreq, baseFreq * 1.18, 95);
    }

    public void playWinChime() {
        if (muted) return;
        new Thread(() -> {
            playSync(523.25, 523.25, 110);
            playSync(659.25, 659.25, 110);
            playSync(783.99, 1046.50, 220);
        }).start();
    }

    private void playSineBurst(double f0, double f1, int ms) {
        new Thread(() -> playSync(f0, f1, ms)).start();
    }

    private void playSync(double f0, double f1, int durationMs) {
        try {
            int sr = 22050;
            int samples = Math.max(256, (sr * durationMs) / 1000);
            short[] pcm = new short[samples];
            double phase = 0.0;
            for (int i = 0; i < samples; i++) {
                double t = i / (double) samples;
                double freq = f0 + (f1 - f0) * t;
                double env = Math.sin(Math.PI * t);
                pcm[i] = (short) (Math.sin(phase) * env * 7200.0);
                phase += (2.0 * Math.PI * freq) / sr;
            }
            AudioTrack track = new AudioTrack.Builder()
                    .setAudioAttributes(new AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build())
                    .setAudioFormat(new AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sr)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build())
                    .setBufferSizeInBytes(pcm.length * 2)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build();
            track.write(pcm, 0, pcm.length);
            track.play();
            Thread.sleep(durationMs + 25L);
            track.release();
        } catch (Throwable ignored) {}
    }
}
