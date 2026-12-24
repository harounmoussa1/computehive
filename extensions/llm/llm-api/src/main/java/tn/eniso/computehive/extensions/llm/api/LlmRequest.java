package tn.eniso.computehive.extensions.llm.api;

public record LlmRequest(String systemPrompt, String userPrompt, String jsonSchema) {
}
