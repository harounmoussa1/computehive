package tn.eniso.computehive.modules.files.ws.rest;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import tn.eniso.computehive.core.infra.exception.ValidationException;
import tn.eniso.computehive.core.infra.ref.UserRef;
import tn.eniso.computehive.extensions.files.api.FileStorageException;
import tn.eniso.computehive.modules.files.infra.FileInfo;
import tn.eniso.computehive.modules.files.infra.FileKind;
import tn.eniso.computehive.modules.files.service.api.FilesModule;

import java.io.InputStream;
import java.net.URI;
import java.util.List;
import java.util.Locale;

@RestController
@RequestMapping("/api/library")
public class LibraryController {

    private final FilesModule files;

    public LibraryController(FilesModule files) {
        this.files = files;
    }

    @PostMapping("/{kind}/{name}")
    public ResponseEntity<FileInfo> upload(
        Authentication authentication,
        @PathVariable String kind,
        @PathVariable String name,
        InputStream zip) {

        FileInfo file = files.upload(
            currentUser(authentication),
            kindOf(kind),
            name,
            zip
        );

        return ResponseEntity
            .created(URI.create("/api/library/" + file.id()))
            .body(file);
    }

    @GetMapping
    public List<FileInfo> list(
        Authentication authentication,
        @RequestParam(required = false) FileKind kind) {

        return files.listOf(authentication.getName(), kind);
    }

    @GetMapping("/{id}")
    public FileInfo get(
        Authentication authentication,
        @PathVariable String id) {

        return files.find(authentication.getName(), id)
            .orElseThrow(() ->
                new NotFoundException("File", id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(
        Authentication authentication,
        @PathVariable String id) {

        files.delete(authentication.getName(), id);

        return ResponseEntity.noContent().build();
    }

    @ExceptionHandler(FileStorageException.class)
    public ProblemDetail storageUnavailable(
        FileStorageException exception) {

        return ProblemDetail.forStatusAndDetail(
            HttpStatus.SERVICE_UNAVAILABLE,
            exception.getMessage()
        );
    }

    private static UserRef currentUser(
        Authentication authentication) {

        if (authentication.getDetails() instanceof UserRef user) {
            return user;
        }

        String type = authentication.getAuthorities()
            .stream()
            .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"))
            ? "ADMIN"
            : "MEMBER";

        return new UserRef(
            authentication.getName(),
            null,
            type
        );
    }

    private static FileKind kindOf(String path) {

        return switch (path.toLowerCase(Locale.ROOT)) {
            case "code" -> FileKind.CODE;
            case "datasets" -> FileKind.DATASET;
            default -> throw new ValidationException(
                "unknown library section: "
                    + path + " (code or datasets)"
            );
        };
    }
}
