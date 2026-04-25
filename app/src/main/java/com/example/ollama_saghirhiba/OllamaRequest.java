package com.example.ollama_saghirhiba;

public class OllamaRequest {
    private String model;
    private String prompt;
    private boolean stream;

    public OllamaRequest(String model, String prompt, boolean stream) {
        this.model = model;
        this.prompt = prompt;
        this.stream = stream;
    }

    // Getters and Setters if needed
}