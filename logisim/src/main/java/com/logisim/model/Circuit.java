package com.logisim.model;

public class Circuit {
    private Long id;
    private Long projectId;
    private String name;
    private String data; // simple text representation of circuit (could be JSON/XML)

    public Circuit() {}

    public Circuit(Long id, Long projectId, String name, String data) {
        this.id = id;
        this.projectId = projectId;
        this.name = name;
        this.data = data;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Long getProjectId() { return projectId; }
    public void setProjectId(Long projectId) { this.projectId = projectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getData() { return data; }
    public void setData(String data) { this.data = data; }

    @Override
    public String toString() {
        return name == null ? (id == null ? "<unnamed>" : "Circuit " + id) : name;
    }
}
