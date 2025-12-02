package com.logisim.model;

public class XorGate extends Gate {
    public XorGate() {
        setInputCount(2);
        setOutputCount(1);
        setName("XOR");
    }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        boolean out = false;
        if (inputs != null && inputs.length > 0) {
            for (boolean b : inputs) out ^= b;
        }
        return new boolean[]{out};
    }
}
