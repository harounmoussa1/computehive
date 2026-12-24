package tn.eniso.computehive.extensions.llm.api;

public interface LlmClient {

    /** @throws LlmUnavailableException si le modèle ne peut pas répondre */
    LlmAnswer complete(LlmRequest request);
}
