package com.logisim.model;

public class OrGate extends Gate {
    public OrGate() {
        setInputCount(2);
        setOutputCount(1);
        setName("OR");
    }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        boolean out = false;
        if (inputs != null) {
            for (boolean b : inputs) out |= b;
        }
        return new boolean[]{out};
    }
}
