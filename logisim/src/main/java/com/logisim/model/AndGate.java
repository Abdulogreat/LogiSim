package com.logisim.model;

public class AndGate extends Gate {
    public AndGate() {
        setInputCount(2);
        setOutputCount(1);
        setName("AND");
    }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        boolean out = false;
        if (inputs != null && inputs.length > 0) {
            out = true;
            for (boolean b : inputs) out &= b;
        }
        return new boolean[]{out};
    }
}
