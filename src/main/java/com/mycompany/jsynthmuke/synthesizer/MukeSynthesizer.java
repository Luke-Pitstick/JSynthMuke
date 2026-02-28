package com.mycompany.jsynthmuke.synthesizer;

import com.jsyn.*;
import com.jsyn.unitgen.*;

public class MukeSynthesizer {
    public Synthesizer synth;
    public Oscillator oscillator;
    public Filter filter;
    public LineOut lineOut;
    public int attack;
    public int decay;
    public double sustain;
    public int release;
    public double defaultAmp;
    public volatile boolean noteOn;

    private volatile Thread adsrThread;

    public MukeSynthesizer() {
        synth = JSyn.createSynthesizer();

        oscillator = new Oscillator(WaveType.SAWTOOTH);
        synth.add(oscillator);

        filter = new Filter();
        synth.add(filter);

        lineOut = new LineOut();
        synth.add(lineOut);

        oscillator.output.connect(filter.input);
        filter.output.connect(0, lineOut.input, 0);
        filter.output.connect(0, lineOut.input, 1);

        synth.start();
        oscillator.frequency.set(0);
        noteOn = false;
    }

    public void startNote(double freq) {
        noteOn = true;

        // Cancel any in-progress ADSR
        Thread prev = adsrThread;
        if (prev != null) {
            prev.interrupt();
        }

        oscillator.amplitude.set(0);
        oscillator.frequency.set(freq);
        lineOut.start();

        Thread t = new Thread(this::runAdsr);
        t.setDaemon(true);
        adsrThread = t;
        t.start();
    }

    private void runAdsr() {
        try {
            // Attack: ramp amplitude from 0 to defaultAmp
            long attackStep = Math.max(1L, attack / 100L);
            for (int i = 1; i <= 100; i++) {
                if (!noteOn || Thread.currentThread().isInterrupted()) {
                    runRelease();
                    return;
                }
                Thread.sleep(attackStep);
                oscillator.amplitude.set(defaultAmp * i / 100.0);
            }

            // Decay: ramp amplitude from defaultAmp down to sustainLevel
            double sustainLevel = defaultAmp * (1.0 - sustain / 100.0);
            long decayStep = Math.max(1L, decay / 100L);
            for (int i = 1; i <= 100; i++) {
                if (!noteOn || Thread.currentThread().isInterrupted()) {
                    runRelease();
                    return;
                }
                Thread.sleep(decayStep);
                oscillator.amplitude.set(defaultAmp + (sustainLevel - defaultAmp) * i / 100.0);
            }

            oscillator.amplitude.set(sustainLevel);

            // Hold at sustain level until note is released
            while (noteOn && !Thread.currentThread().isInterrupted()) {
                Thread.sleep(5);
            }

            runRelease();

        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            // New note started; new thread handles audio from here
        }
    }

    public void stopNote() {
        noteOn = false;
        // The ADSR thread detects noteOn=false and performs the release.
        // If no ADSR thread is alive (e.g. playNoteForTime), run release directly.
        Thread curr = adsrThread;
        if (curr == null || !curr.isAlive()) {
            Thread t = new Thread(() -> {
                try {
                    runRelease();
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                }
            });
            t.setDaemon(true);
            t.start();
        }
    }

    private void runRelease() throws InterruptedException {
        double startAmp = oscillator.amplitude.get();
        long releaseStep = Math.max(1L, release / 100L);
        for (int i = 1; i <= 100; i++) {
            if (noteOn) return; // New note started; abort release
            Thread.sleep(releaseStep);
            oscillator.amplitude.set(startAmp * (100 - i) / 100.0);
        }
        if (!noteOn) {
            oscillator.amplitude.set(0);
            oscillator.frequency.set(0);
            lineOut.stop();
        }
    }

    // Plays the note for a fixed duration without ADSR
    public void playNoteForTime(double freq, int time) {
        oscillator.frequency.set(freq);
        lineOut.start();
        try {
            Thread.sleep(time);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        lineOut.stop();
    }

    public Synthesizer getSynth() {
        return synth;
    }

    public void setDefaultAmp(double defaultAmp) {
        this.defaultAmp = defaultAmp;
    }

    public void setAttack(int attack) {
        this.attack = attack;
    }

    public void setDecay(int decay) {
        this.decay = decay;
    }

    public void setSustain(double sustain) {
        this.sustain = sustain;
    }

    public void setRelease(int release) {
        this.release = release;
    }

    public void setNoteOn(boolean noteOn) {
        this.noteOn = noteOn;
    }
}
