package com.codeshield.model;

public class CWEReference {
    private String cweId;
    private String name;
    private String description;

    public CWEReference(String cweId, String name, String description) {
        this.cweId = cweId;
        this.name = name;
        this.description = description;
    }

    public String getCweId() {
        return cweId;
    }

    public void setCweId(String cweId) {
        this.cweId = cweId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
