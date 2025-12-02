package com.logisim.model;

public class LedComponent extends Component {
    private boolean lit;

    public LedComponent() {
        setInputCount(1);
        setOutputCount(0);
        setName("LED");
    }

    public boolean isLit() { return lit; }
    public void setLit(boolean lit) { this.lit = lit; }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        boolean in = (inputs != null && inputs.length > 0) ? inputs[0] : false;
        setLit(in);
        return new boolean[0];
    }
}
