package tn.eniso.computehive.modules.quotas.infra;
import java.time.Instant;
/** Une consommation attribuée au jour de fin du job (pas une mesure matérielle). */
public record UsageEvent(String jobId, String userId, String userName, boolean gpu, long seconds, Instant finishedAt) {}
