package com.logisim.model;

public class NotGate extends Gate {
    public NotGate() {
        setInputCount(1);
        setOutputCount(1);
        setName("NOT");
    }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        boolean in = (inputs != null && inputs.length > 0) ? inputs[0] : false;
        return new boolean[]{!in};
    }
}
