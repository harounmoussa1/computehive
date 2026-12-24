package tn.eniso.computehive.modules.diagnostics.service.api;

import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisInfo;
import java.util.Optional;

public interface DiagnosticsModule {

    Optional<DiagnosisInfo> findByJob(String jobId);

    /** Relance le diagnostic de la dernière tentative échouée du job. */
    DiagnosisInfo retry(String jobId);
}
