package tn.eniso.computehive.drivers.llmollama;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import java.time.Duration;

@ConfigurationProperties("computehive.llm.ollama")
public record OllamaProperties(
    @DefaultValue("http://localhost:11434") String url,
    @DefaultValue("qwen2.5:7b-instruct") String model,
    @DefaultValue("5m") Duration timeout,
    @DefaultValue("8192") int numCtx) {
}
