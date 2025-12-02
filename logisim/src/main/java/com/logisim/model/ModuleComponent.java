package com.logisim.model;

public class ModuleComponent extends Component {
    private Long referencedCircuitId;

    public ModuleComponent() {
        setInputCount(1);
        setOutputCount(1);
        setName("MODULE");
    }

    public Long getReferencedCircuitId() { return referencedCircuitId; }
    public void setReferencedCircuitId(Long referencedCircuitId) { this.referencedCircuitId = referencedCircuitId; }

    @Override
    public boolean[] evaluate(boolean[] inputs) {
        // For simplicity, this default implementation echoes input to output.
        boolean out = (inputs != null && inputs.length > 0) ? inputs[0] : false;
        return new boolean[]{out};
    }
}
