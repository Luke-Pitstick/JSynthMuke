package com.mycompany.jsynthmuke.synthesizer;

import com.jsyn.unitgen.*;

public class Oscillator extends UnitOscillator {
    private WaveType type;

    public Oscillator(WaveType type) {
        this.type = type;
    }

    @Override
    public void generate(int start, int limit) {
        switch (type) {
            case SAWTOOTH -> generateSawtooth(start, limit);
            case SQUARE   -> generateSquare(start, limit);
            case SINE     -> generateSine(start, limit);
            case TRIANGLE -> generateTriangle(start, limit);
        }
    }

    private void generateSawtooth(int start, int limit) {
        double[] frequencies = frequency.getValues();
        double[] amplitudes = amplitude.getValues();
        double[] outputs = output.getValues();
        double currentPhase = phase.getValue();

        for (int i = start; i < limit; i++) {
            double phaseIncrement = convertFrequencyToPhaseIncrement(frequencies[i]);
            currentPhase = incrementWrapPhase(currentPhase, phaseIncrement);
            outputs[i] = currentPhase * amplitudes[i];
        }

        phase.setValue(currentPhase);
    }

    private void generateSquare(int start, int limit) {
        double[] frequencies = frequency.getValues();
        double[] amplitudes = amplitude.getValues();
        double[] outputs = output.getValues();
        double currentPhase = phase.getValue();

        for (int i = start; i < limit; i++) {
            double phaseIncrement = convertFrequencyToPhaseIncrement(frequencies[i]);
            currentPhase = incrementWrapPhase(currentPhase, phaseIncrement);
            double ampl = amplitudes[i];
            outputs[i] = (currentPhase < 0.0) ? -ampl : ampl;
        }

        phase.setValue(currentPhase);
    }

    private void generateSine(int start, int limit) {
        double[] frequencies = frequency.getValues();
        double[] amplitudes = amplitude.getValues();
        double[] outputs = output.getValues();
        double currentPhase = phase.getValue();

        for (int i = start; i < limit; i++) {
            double phaseIncrement = convertFrequencyToPhaseIncrement(frequencies[i]);
            currentPhase = incrementWrapPhase(currentPhase, phaseIncrement);
            outputs[i] = amplitudes[i] * Math.sin(currentPhase * Math.PI);
        }

        phase.setValue(currentPhase);
    }

    private void generateTriangle(int start, int limit) {
        double[] frequencies = frequency.getValues();
        double[] amplitudes = amplitude.getValues();
        double[] outputs = output.getValues();
        double currentPhase = phase.getValue();

        for (int i = start; i < limit; i++) {
            double phaseIncrement = convertFrequencyToPhaseIncrement(frequencies[i]);
            currentPhase = incrementWrapPhase(currentPhase, phaseIncrement);
            // Triangle: peak at phase=0, troughs at phase=±1
            outputs[i] = amplitudes[i] * (1.0 - 2.0 * Math.abs(currentPhase));
        }

        phase.setValue(currentPhase);
    }

    public void setType(WaveType type) {
        this.type = type;
    }
}
