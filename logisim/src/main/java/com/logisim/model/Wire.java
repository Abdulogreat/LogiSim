package com.logisim.model;

import java.util.UUID;

public class Wire {
    private String id;
    private String sourceComponentId;
    private int sourceOutputIndex;
    private String targetComponentId;
    private int targetInputIndex;
    private String color; // hex

    public Wire() {
        id = UUID.randomUUID().toString();
        color = "#000000";
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSourceComponentId() { return sourceComponentId; }
    public void setSourceComponentId(String sourceComponentId) { this.sourceComponentId = sourceComponentId; }

    public int getSourceOutputIndex() { return sourceOutputIndex; }
    public void setSourceOutputIndex(int sourceOutputIndex) { this.sourceOutputIndex = sourceOutputIndex; }

    public String getTargetComponentId() { return targetComponentId; }
    public void setTargetComponentId(String targetComponentId) { this.targetComponentId = targetComponentId; }

    public int getTargetInputIndex() { return targetInputIndex; }
    public void setTargetInputIndex(int targetInputIndex) { this.targetInputIndex = targetInputIndex; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }
}
