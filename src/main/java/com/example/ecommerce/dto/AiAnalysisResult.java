package com.example.ecommerce.dto;

import java.util.List;

public class AiAnalysisResult {
    private String sentiment;
    private List<String> keywords;

    public String getSentiment() { return sentiment; }
    public void setSentiment(String sentiment) { this.sentiment = sentiment; }

    public List<String> getKeywords() { return keywords; }
    public void setKeywords(List<String> keywords) { this.keywords = keywords; }
}