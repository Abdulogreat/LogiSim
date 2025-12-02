package com.logisim.model;

import java.util.UUID;

public abstract class Component {
    private String id;
    private String name;
    private Position position;
    private int inputCount;
    private int outputCount;

    public Component() {
        this.id = UUID.randomUUID().toString();
        this.position = new Position(10, 10);
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Position getPosition() { return position; }
    public void setPosition(Position position) { this.position = position; }

    public int getInputCount() { return inputCount; }
    public void setInputCount(int inputCount) { this.inputCount = inputCount; }

    public int getOutputCount() { return outputCount; }
    public void setOutputCount(int outputCount) { this.outputCount = outputCount; }

    public abstract boolean[] evaluate(boolean[] inputs);
}
