package com.logisim.model;

public class SwitchComponent extends Component {
    private boolean state;

    public SwitchComponent() {
        setInputCount(0);
        setOutputCount(1);
        setName("SWITCH");
    }

    public boolean isOn() { return state; }
    public void setOn(boolean state) { this.state = state; }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        return new boolean[]{state};
    }
}
