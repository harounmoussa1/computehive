package tn.eniso.computehive.modules.diagnostics.service.impl;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;
import java.time.Duration;

/** Réglages computehive.diagnostics.*. La réservation (lease) doit dépasser le délai maximal du modèle. */
@ConfigurationProperties("computehive.diagnostics")
public record DiagnosticsProperties(
    @DefaultValue("5s") Duration pollInterval,
    @DefaultValue("3") int maxAttempts,
    @DefaultValue("30s") Duration retryDelay,
    @DefaultValue("10m") Duration lease,
    @DefaultValue("8192") int maxLogBytes) {
}
