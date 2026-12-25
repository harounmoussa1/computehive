package tn.eniso.computehive.modules.diagnostics.ws.rest;

import tn.eniso.computehive.modules.jobs.service.api.JobsModule;
import tn.eniso.computehive.modules.users.service.api.UsersModule;
import tn.eniso.computehive.modules.users.infra.UserInfo;
import org.springframework.security.core.Authentication;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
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
    private final JobsModule jobs;
    private final UsersModule users;

    public DiagnosticsController(DiagnosticsModule diagnostics, JobsModule jobs, UsersModule users) {
        this.diagnostics = diagnostics;
        this.jobs = jobs;
        this.users = users;
    }

    @GetMapping("/{jobId}")
    public DiagnosisInfo get(@PathVariable("jobId") String jobId, Authentication authentication) {
        authorize(jobId, authentication);
        return diagnostics.findByJob(jobId).orElseThrow(() -> new NotFoundException("Diagnosis of job", jobId));
    }

    @PostMapping("/{jobId}/retry")
    public DiagnosisInfo retry(@PathVariable("jobId") String jobId, Authentication authentication) {
        authorize(jobId, authentication);
        return diagnostics.retry(jobId);
    }

    /** ADMIN : tout. MEMBER : ses propres jobs, et seulement si les diagnostics lui sont autorisés. */
    private void authorize(String jobId, Authentication authentication) {
        boolean admin = authentication.getAuthorities().stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
        if (admin) {
            return;
        }
        jobs.findById(jobId)
            .filter(job -> job.owner().id().equals(authentication.getName()))
            .orElseThrow(() -> new NotFoundException("Job", jobId));
        boolean allowed = users.findById(authentication.getName())
            .map(UserInfo::diagnosticsAllowed)
            .orElse(false);
        if (!allowed) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Diagnostics are not enabled for this account");
        }
    }
}
