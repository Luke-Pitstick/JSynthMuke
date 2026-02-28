package com.mycompany.jsynthmuke.components;

import java.util.HashMap;
import java.util.Map;

public class Keyboard {

    /*
     * Maps a keyboard key (note name + octave digit) to a frequency in Hz.
     * Base frequencies are for octave 1; higher octaves double the frequency.
     */

    private final Map<String, String> keys;
    private final Map<String, Double> notes;

    public Keyboard() {
        notes = new HashMap<>();
        notes.put("cN", 32.703);
        notes.put("dF", 34.648);
        notes.put("dN", 36.708);
        notes.put("eF", 38.891);
        notes.put("eN", 41.203);
        notes.put("fN", 43.654);
        notes.put("gF", 46.249);
        notes.put("gN", 48.999);
        notes.put("aF", 51.913);
        notes.put("aN", 55.000);
        notes.put("bF", 58.270);
        notes.put("bN", 61.735);

        keys = new HashMap<>();
        // Lower octave row (z-m row)
        keys.put("z", "cN1");
        keys.put("s", "dF1");
        keys.put("x", "dN1");
        keys.put("d", "eF1");
        keys.put("c", "eN1");
        keys.put("v", "fN1");
        keys.put("g", "gF1");
        keys.put("b", "gN1");
        keys.put("h", "aF1");
        keys.put("n", "aN1");
        keys.put("j", "bF1");
        keys.put("m", "bN1");
        // Middle octave row (q-u row)
        keys.put("q", "cN2");
        keys.put("2", "dF2");
        keys.put("w", "dN2");
        keys.put("3", "eF2");
        keys.put("e", "eN2");
        keys.put("r", "fN2");
        keys.put("5", "gF2");
        keys.put("t", "gN2");
        keys.put("6", "aF2");
        keys.put("y", "aN2");
        keys.put("7", "bF2");
        keys.put("u", "bN2");
        // Upper octave row (i-p row)
        keys.put("i", "cN3");
        keys.put("9", "dF3");
        keys.put("o", "dN3");
        keys.put("0", "eF3");
        keys.put("p", "eN3");
    }

    public Double getFrequency(String note, int octave) {
        Double base = notes.get(note);
        if (base == null) return null;
        return base * Math.pow(2, octave - 1);
    }

    public String getNoteName(String key) {
        return keys.get(key);
    }
}
