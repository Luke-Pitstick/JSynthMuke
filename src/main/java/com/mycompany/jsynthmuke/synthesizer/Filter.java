package com.mycompany.jsynthmuke.synthesizer;

import com.jsyn.unitgen.*;

public class Filter extends FilterHighPass {

    public Filter(double frequency, double amplitude) {
        this.frequency.set(frequency);
        this.amplitude.set(amplitude);
    }

    public Filter() {
        this.frequency.set(500);
        this.amplitude.set(50);
    }
}
