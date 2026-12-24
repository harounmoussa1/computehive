package tn.eniso.computehive.modules.jobs.ws.rest;

import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.core.infra.ref.UserRef;
import tn.eniso.computehive.modules.jobs.infra.JobInfo;
import tn.eniso.computehive.modules.jobs.infra.JobQuery;
import tn.eniso.computehive.modules.jobs.infra.JobStatus;
import tn.eniso.computehive.modules.jobs.service.api.JobsModule;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/jobs")
public class JobsController {

    private final JobsModule jobs;

    public JobsController(JobsModule jobs) {
        this.jobs = jobs;
    }

    @PostMapping
    public ResponseEntity<JobInfo> submit(
        Authentication authentication,
        @RequestBody SubmitJobRequest request) {

        UserRef owner = currentUser(authentication);

        JobInfo job = jobs.submit(
            request.toSubmission(owner)
        );

        return ResponseEntity
            .created(URI.create("/api/jobs/" + job.id()))
            .body(job);
    }

    @DeleteMapping("/{id}")
    public JobInfo cancel(
        @PathVariable String id,
        Authentication authentication) {

        JobInfo job = getAuthorizedJob(id, authentication);

        return jobs.cancel(job.id());
    }

    @GetMapping("/{id}")
    public JobInfo get(
        @PathVariable String id,
        Authentication authentication) {

        return getAuthorizedJob(id, authentication);
    }

    @GetMapping
    public List<JobInfo> list(
        @RequestParam(required = false) JobStatus status,
        @RequestParam(required = false) String owner,
        Authentication authentication) {

        boolean admin = isAdmin(authentication);

        // Un MEMBER ne peut jamais choisir l'identifiant
        // d'un autre propriétaire.
        String effectiveOwner = admin
            ? owner
            : authentication.getName();

        return jobs.findByQuery(
            new JobQuery(status, effectiveOwner)
        );
    }

    private JobInfo getAuthorizedJob(
        String id,
        Authentication authentication) {

        JobInfo job = jobs.findById(id)
            .orElseThrow(() ->
                new NotFoundException("Job", id));

        if (!isAdmin(authentication)
            && !job.owner().id().equals(authentication.getName())) {

            throw new NotFoundException("Job", id);
        }

        return job;
    }

    private static UserRef currentUser(
        Authentication authentication) {

        return new UserRef(
            authentication.getName(),
            null,
            isAdmin(authentication) ? "ADMIN" : "MEMBER"
        );
    }

    private static boolean isAdmin(
        Authentication authentication) {

        return authentication.getAuthorities()
            .stream()
            .anyMatch(authority ->
                authority.getAuthority().equals("ROLE_ADMIN"));
    }
}
