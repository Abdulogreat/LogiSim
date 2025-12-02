package com.logisim.model;

import java.util.ArrayList;
import java.util.List;

public class CircuitData {
    private List<Component> components = new ArrayList<>();
    private List<Wire> wires = new ArrayList<>();

    public List<Component> getComponents() { return components; }
    public void setComponents(List<Component> components) { this.components = components; }

    public List<Wire> getWires() { return wires; }
    public void setWires(List<Wire> wires) { this.wires = wires; }
}
