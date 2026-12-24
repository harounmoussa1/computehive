package tn.eniso.computehive.modules.diagnostics.service.impl;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.modules.diagnostics.infra.Diagnosis;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisInfo;
import tn.eniso.computehive.modules.diagnostics.service.api.DiagnosticsModule;
import tn.eniso.computehive.modules.diagnostics.service.impl.entity.DiagnosisCrudService;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import java.time.Clock;
import java.util.Optional;

@Service
public class DiagnosticsModuleImpl implements DiagnosticsModule {

    private final DiagnosisCrudService diagnoses;
    private final Clock clock;

    public DiagnosticsModuleImpl(DiagnosisCrudService diagnoses, ObjectProvider<Clock> clock) {
        this.diagnoses = diagnoses;
        this.clock = clock.getIfAvailable(Clock::systemUTC);
    }

    @Override
    public Optional<DiagnosisInfo> findByJob(String jobId) {
        return diagnoses.findLatestByJob(jobId).map(DiagnosisInfo::of);
    }

    @Override
    public DiagnosisInfo retry(String jobId) {
        Diagnosis latest = diagnoses.findLatestByJob(jobId)
            .orElseThrow(() -> new NotFoundException("Diagnosis of job", jobId));
        return DiagnosisInfo.of(diagnoses.update(latest.getId(), d -> d.retry(clock.instant())));
    }
}
