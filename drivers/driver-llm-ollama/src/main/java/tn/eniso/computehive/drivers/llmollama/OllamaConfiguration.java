package tn.eniso.computehive.drivers.llmollama;

import tn.eniso.computehive.extensions.llm.api.LlmClient;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(OllamaProperties.class)
public class OllamaConfiguration {

    @Bean
    LlmClient llmClient(OllamaProperties properties) {
        return new OllamaLlmClient(properties);
    }
}
