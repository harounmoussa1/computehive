package tn.eniso.computehive.drivers.llmollama;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import tn.eniso.computehive.extensions.llm.api.LlmAnswer;
import tn.eniso.computehive.extensions.llm.api.LlmClient;
import tn.eniso.computehive.extensions.llm.api.LlmRequest;
import tn.eniso.computehive.extensions.llm.api.LlmUnavailableException;
import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerConfig;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/** Appelle POST /api/chat. Pas de retry ici : le worker s'en charge. */
class OllamaLlmClient implements LlmClient {

    private final OllamaProperties properties;
    private final ObjectMapper mapper = new ObjectMapper();
    private final HttpClient http = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build();
    private final CircuitBreaker circuit = CircuitBreaker.of("ollama", CircuitBreakerConfig.custom()
        .slidingWindowSize(5)
        .minimumNumberOfCalls(3)
        .waitDurationInOpenState(Duration.ofSeconds(60))
        .build());

    OllamaLlmClient(OllamaProperties properties) {
        this.properties = properties;
    }

    @Override
    public LlmAnswer complete(LlmRequest request) {
        try {
            return circuit.executeSupplier(() -> call(request));
        } catch (CallNotPermittedException e) {
            throw new LlmUnavailableException("circuit open", false, e);
        }
    }

    private LlmAnswer call(LlmRequest request) {
        try {
            HttpRequest post = HttpRequest.newBuilder(URI.create(properties.url() + "/api/chat"))
                .timeout(properties.timeout())
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body(request)))
                .build();
            HttpResponse<String> response = http.send(post, HttpResponse.BodyHandlers.ofString());
            if (response.statusCode() != 200) {
                throw new LlmUnavailableException("Ollama answered " + response.statusCode(), true, null);
            }
            String text = mapper.readTree(response.body()).path("message").path("content").asText();
            return new LlmAnswer(text, properties.model());
        } catch (IOException e) {
            throw new LlmUnavailableException("Ollama unreachable: " + e.getMessage(), true, e);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new LlmUnavailableException("interrupted", true, e);
        }
    }

    private String body(LlmRequest request) throws IOException {
        ObjectNode body = mapper.createObjectNode();
        body.put("model", properties.model());
        body.put("stream", false);
        body.set("format", mapper.readTree(request.jsonSchema()));
        body.putObject("options").put("temperature", 0.1).put("num_ctx", properties.numCtx());
        ArrayNode messages = body.putArray("messages");
        messages.addObject().put("role", "system").put("content", request.systemPrompt());
        messages.addObject().put("role", "user").put("content", request.userPrompt());
        return mapper.writeValueAsString(body);
    }
}
