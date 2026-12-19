package com.devbrief.config;

/**
 * Data model representing the local DevBrief configuration stored in ~/.devbrief/config.json.
 */
public class DevBriefConfig {

    private String apiKey;
    private String model;

    public DevBriefConfig() {
    }

    public String getApiKey() {
        return apiKey;
    }

    public void setApiKey(String apiKey) {
        this.apiKey = apiKey;
    }

    public String getModel() {
        return model;
    }

    public void setModel(String model) {
        this.model = model;
    }
}
