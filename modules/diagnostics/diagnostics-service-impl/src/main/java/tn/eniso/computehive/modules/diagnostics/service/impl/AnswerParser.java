package tn.eniso.computehive.modules.diagnostics.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisCategory;
import org.springframework.stereotype.Component;
import java.util.Arrays;

/** Valide la réponse du modèle avant tout enregistrement. */
@Component
public class AnswerParser {

    static final int MAX_CHARS = 2000;

    private final ObjectMapper mapper = new ObjectMapper();

    public record Parsed(DiagnosisCategory category, String cause, String suggestion) {
    }

    /** @throws IllegalArgumentException si la réponse n'est pas le JSON attendu */
    public Parsed parse(String text) {
        JsonNode json;
        try {
            json = mapper.readTree(text == null ? "" : text);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("the model did not answer with JSON", e);
        }
        return new Parsed(category(json.path("category").asText()), text(json, "cause"), text(json, "suggestion"));
    }

    private static DiagnosisCategory category(String name) {
        return Arrays.stream(DiagnosisCategory.values()).filter(c -> c.name().equals(name))
            .findFirst().orElse(DiagnosisCategory.UNKNOWN);
    }

    private static String text(JsonNode json, String field) {
        JsonNode node = json.path(field);
        if (!node.isTextual() || node.asText().isBlank()) {
            throw new IllegalArgumentException("missing field: " + field);
        }
        String value = node.asText().strip();
        return value.length() <= MAX_CHARS ? value : value.substring(0, MAX_CHARS);
    }
}
