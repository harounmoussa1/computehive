package tn.eniso.computehive.modules.diagnostics.ws.rest;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisInfo;
import tn.eniso.computehive.modules.diagnostics.service.api.DiagnosticsModule;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/diagnostics/jobs")
public class DiagnosticsController {

    private final DiagnosticsModule diagnostics;

    public DiagnosticsController(DiagnosticsModule diagnostics) {
        this.diagnostics = diagnostics;
    }

    @GetMapping("/{jobId}")
    public DiagnosisInfo get(@PathVariable("jobId") String jobId) {
        return diagnostics.findByJob(jobId).orElseThrow(() -> new NotFoundException("Diagnosis of job", jobId));
    }

    @PostMapping("/{jobId}/retry")
    public DiagnosisInfo retry(@PathVariable("jobId") String jobId) {
        return diagnostics.retry(jobId);
    }
}
