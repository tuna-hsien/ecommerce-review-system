package com.example.ecommerce.service;

import com.example.ecommerce.dto.AiAnalysisResult;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class GeminiIntegrationService {

    @Value("${gemini.api.key}")
    private String apiKey;

    private final String GEMINI_URL = "https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent";
    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public AiAnalysisResult analyzeReview(String content) {
        try {
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.set("x-goog-api-key", apiKey);

            String prompt = "你是一個專業的電商評論分析師。請分析以下使用者評論，並嚴格以 JSON 格式回傳結果。" +
                            "JSON 必須包含兩個欄位：" +
                            "1. 'sentiment' (字串，只能是 '正向'、'負向' 或 '中立')" +
                            "2. 'keywords' (陣列，包含 3 到 5 個關鍵字)。" +
                            "不要輸出任何其他文字。評論內容：" + content;

            Map<String, Object> textPart = Map.of("text", prompt);
            Map<String, Object> parts = Map.of("parts", List.of(textPart));
            Map<String, Object> contents = Map.of("contents", List.of(parts));
            Map<String, Object> generationConfig = Map.of("responseMimeType", "application/json");

            Map<String, Object> requestBody = new HashMap<>(contents);
            requestBody.put("generationConfig", generationConfig);

            HttpEntity<Map<String, Object>> entity = new HttpEntity<>(requestBody, headers);
            ResponseEntity<String> response = restTemplate.postForEntity(GEMINI_URL, entity, String.class);

            JsonNode rootNode = objectMapper.readTree(response.getBody());
            String jsonContent = rootNode.path("candidates").get(0)
                                         .path("content")
                                         .path("parts").get(0)
                                         .path("text").asText();

            return objectMapper.readValue(jsonContent, AiAnalysisResult.class);

        } catch (Exception e) {
            System.err.println("Gemini API 分析失敗: " + e.getMessage());
            AiAnalysisResult fallback = new AiAnalysisResult();
            fallback.setSentiment("未分類");
            fallback.setKeywords(List.of("分析失敗"));
            return fallback;
        }
    }
}