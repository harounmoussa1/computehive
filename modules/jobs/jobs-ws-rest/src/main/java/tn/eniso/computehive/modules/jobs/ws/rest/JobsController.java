package tn.eniso.computehive.modules.jobs.ws.rest;

import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ContentDisposition;
import org.springframework.http.MediaType;
import tn.eniso.computehive.extensions.files.api.FileKey;
import tn.eniso.computehive.extensions.files.api.FileStore;
import tn.eniso.computehive.extensions.files.api.StoredFile;
import java.util.ArrayList;
import tn.eniso.computehive.modules.jobs.infra.JobBundle;
import tn.eniso.computehive.modules.machines.service.api.MachinesModule;
import tn.eniso.computehive.modules.files.service.api.FilesModule;
import tn.eniso.computehive.modules.files.infra.FileInfo;
import tn.eniso.computehive.modules.files.infra.FileKind;
import tn.eniso.computehive.core.infra.exception.ValidationException;
import org.springframework.http.ResponseEntity;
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

    private final MachinesModule machines;
    private final FilesModule files;
    private final FileStore store;

    public JobsController(JobsModule jobs, MachinesModule machines, FilesModule files, FileStore store) {
        this.jobs = jobs;
        this.machines = machines;
        this.files = files;
        this.store = store;
    }

    @PostMapping
    public ResponseEntity<JobInfo> submit(
        Authentication authentication,
        @RequestBody SubmitJobRequest request) {

        UserRef owner = currentUser(authentication);

        String machineId = request.requirements() == null ? null : request.requirements().machineId();
        if (machineId != null && machines.findById(machineId).isEmpty()) {
            throw new ValidationException("unknown machine: " + machineId);
        }

        JobInfo job = jobs.submit(
            request.toSubmission(owner, bundleOf(request, owner.id()))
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

    /** Modèle final d'un job réussi, pour son propriétaire ou un administrateur. */
    @GetMapping("/{id}/result")
    public ResponseEntity<InputStreamResource> result(
        @PathVariable String id,
        Authentication authentication) {

        JobInfo job = getAuthorizedJob(id, authentication);
        if (job.result() == null) {
            throw new NotFoundException("Result of job", id);
        }
        FileKey key = FileKey.parse(job.result().key());
        StoredFile stored = store.find(key)
            .orElseThrow(() -> new NotFoundException("Result of job", id));

        String filename = job.result().fileName();
        if (filename == null || filename.isBlank()) {
            filename = "result-" + job.id() + ".bin";
        }
        return ResponseEntity.ok()
            .header(HttpHeaders.CONTENT_DISPOSITION, ContentDisposition.attachment()
                .filename(filename, java.nio.charset.StandardCharsets.UTF_8).build().toString())
            .header("X-File-Sha256", stored.sha256())
            .contentType(MediaType.APPLICATION_OCTET_STREAM)
            .contentLength(stored.sizeBytes())
            .body(new InputStreamResource(store.open(key, 0)));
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

    /** Ne résout que les fichiers qui appartiennent à l'utilisateur connecté. */
    private JobBundle bundleOf(SubmitJobRequest request, String ownerId) {
        SubmitJobRequest.Code code = request.code();
        if (code == null) {
            return null;
        }
        List<JobBundle.BundleFile> bundled = new ArrayList<>();
        FileInfo source = owned(ownerId, code.codeFileId(), FileKind.CODE);
        if (source.entries() == null || !source.entries().contains(code.entrypoint())) {
            throw new ValidationException("entrypoint not found in the code archive: " + code.entrypoint());
        }
        bundled.add(toBundleFile(source));
        if (code.datasetFileIds() != null) {
            for (String id : code.datasetFileIds()) {
                bundled.add(toBundleFile(owned(ownerId, id, FileKind.DATASET)));
            }
        }
        return new JobBundle(code.entrypoint(), code.config(), bundled);
    }

    private FileInfo owned(String ownerId, String fileId, FileKind kind) {
        return files.find(ownerId, fileId)
            .filter(file -> file.kind() == kind)
            .orElseThrow(() -> new ValidationException("unknown " + kind + " file: " + fileId));
    }

    private static JobBundle.BundleFile toBundleFile(FileInfo file) {
        return new JobBundle.BundleFile(file.sha256(), file.sha256(), file.sizeBytes(),
            file.kind().name(), file.name());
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

        if (authentication.getDetails() instanceof UserRef user) {
            return user;
        }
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
