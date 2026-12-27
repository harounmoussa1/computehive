
package tn.eniso.computehive.modules.jobs.ws.rest;

import com.fasterxml.jackson.databind.SerializationFeature;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.mockito.Mockito;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.Jackson2ObjectMapperBuilder;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.RequestPostProcessor;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import tn.eniso.computehive.core.infra.exception.ConflictException;
import tn.eniso.computehive.core.infra.ref.MachineRef;
import tn.eniso.computehive.core.infra.ref.UserRef;
import tn.eniso.computehive.core.ws.rest.ApiExceptionHandler;
import tn.eniso.computehive.modules.jobs.infra.JobInfo;
import tn.eniso.computehive.modules.jobs.infra.JobParams;
import tn.eniso.computehive.modules.jobs.infra.JobQuery;
import tn.eniso.computehive.modules.jobs.infra.JobRequirements;
import tn.eniso.computehive.modules.jobs.infra.JobStatus;
import tn.eniso.computehive.modules.jobs.infra.JobSubmission;
import tn.eniso.computehive.modules.jobs.infra.JobType;
import tn.eniso.computehive.modules.jobs.service.api.JobsModule;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class JobsControllerTest {

    private static final Instant T0 =
        Instant.parse("2026-11-21T10:00:00Z");

    private static final UserRef HAROUN =
        new UserRef("u-1", "Haroun", "MEMBER");

    private static final String BODY = """
            {
              "name": "mnist-lr-0.01",
              "type": "MNIST_TRAIN",
              "params": {
                "epochs": 10,
                "learningRate": 0.01,
                "batchSize": 64
              },
              "requirements": {
                "gpu": true,
                "minGpuMemoryMb": 4096
              }
            }
            """;

    private final JobsModule jobs = Mockito.mock(JobsModule.class);

    private MockMvc mvc;

    private static Authentication memberAuthentication() {
        return new UsernamePasswordAuthenticationToken(
            "u-1",
            null,
            List.of(new SimpleGrantedAuthority("ROLE_MEMBER"))
        );
    }

    private static Authentication anotherMemberAuthentication() {
        return new UsernamePasswordAuthenticationToken(
            "u-2",
            null,
            List.of(new SimpleGrantedAuthority("ROLE_MEMBER"))
        );
    }

    private static Authentication adminAuthentication() {
        return new UsernamePasswordAuthenticationToken(
            "admin-1",
            null,
            List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
        );
    }

    private static RequestPostProcessor member() {
        return request -> {
            request.setUserPrincipal(memberAuthentication());
            return request;
        };
    }

    private static RequestPostProcessor anotherMember() {
        return request -> {
            request.setUserPrincipal(anotherMemberAuthentication());
            return request;
        };
    }

    private static RequestPostProcessor admin() {
        return request -> {
            request.setUserPrincipal(adminAuthentication());
            return request;
        };
    }

    private static JobInfo job(JobStatus status, MachineRef machine) {
        return new JobInfo(
            "j-1",
            "mnist-lr-0.01",
            JobType.MNIST_TRAIN,
            HAROUN,
            new JobParams(10, 0.01, 64),
            JobRequirements.gpu(4_096),
            status,
            machine,
            0,
            0,
            null,
            null,
            null,
            null,
            T0,
            null,
            null
        );
    }

    @BeforeEach
    void setUp() {

        var json = new MappingJackson2HttpMessageConverter(
            Jackson2ObjectMapperBuilder.json()
                .featuresToDisable(
                    SerializationFeature.WRITE_DATES_AS_TIMESTAMPS
                )
                .build()
        );

        mvc = MockMvcBuilders
            .standaloneSetup(new JobsController(jobs, org.mockito.Mockito.mock(
                tn.eniso.computehive.modules.machines.service.api.MachinesModule.class), org.mockito.Mockito.mock(
                tn.eniso.computehive.modules.files.service.api.FilesModule.class), org.mockito.Mockito.mock(
                tn.eniso.computehive.extensions.files.api.FileStore.class)))
            .setControllerAdvice(new ApiExceptionHandler())
            .setMessageConverters(json)
            .build();
    }

    @Test
    void submitCreatesTheJobForTheAuthenticatedUser() throws Exception {

        when(jobs.submit(any()))
            .thenReturn(job(JobStatus.PENDING, null));

        mvc.perform(post("/api/jobs")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY))
            .andExpect(status().isCreated())
            .andExpect(header().string(
                "Location", "/api/jobs/j-1"))
            .andExpect(jsonPath("$.status").value("PENDING"))
            .andExpect(jsonPath("$.params.epochs").value(10))
            .andExpect(jsonPath("$.submittedAt")
                .value("2026-11-21T10:00:00Z"));

        ArgumentCaptor<JobSubmission> submission =
            ArgumentCaptor.forClass(JobSubmission.class);

        verify(jobs).submit(submission.capture());

        assertThat(submission.getValue().owner().id())
            .isEqualTo("u-1");

        assertThat(submission.getValue().owner().type())
            .isEqualTo("MEMBER");

        assertThat(submission.getValue().requirements())
            .isEqualTo(JobRequirements.gpu(4_096));
    }

    @Test
    void withoutRequirementsAJobCanRunAnywhere() throws Exception {

        when(jobs.submit(any()))
            .thenReturn(job(JobStatus.PENDING, null));

        mvc.perform(post("/api/jobs")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                                {
                                  "name": "cpu-job",
                                  "type": "MNIST_TRAIN",
                                  "params": {
                                    "epochs": 2,
                                    "learningRate": 0.1,
                                    "batchSize": 32
                                  }
                                }
                                """))
            .andExpect(status().isCreated());

        ArgumentCaptor<JobSubmission> submission =
            ArgumentCaptor.forClass(JobSubmission.class);

        verify(jobs).submit(submission.capture());

        assertThat(submission.getValue().requirements())
            .isEqualTo(JobRequirements.CPU);
    }

    @Test
    void invalidSubmissionsAreBadRequestsWithAClearMessage()
        throws Exception {

        mvc.perform(post("/api/jobs")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace(
                    "\"epochs\": 10",
                    "\"epochs\": 0"
                )))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail")
                .value("params.epochs must be positive"));

        mvc.perform(post("/api/jobs")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace(
                    "MNIST_TRAIN",
                    "BITCOIN_MINING"
                )))
            .andExpect(status().isBadRequest());

        mvc.perform(post("/api/jobs")
                .with(member())
                .contentType(MediaType.APPLICATION_JSON)
                .content(BODY.replace(
                    "\"mnist-lr-0.01\"",
                    "\" \""
                )))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail")
                .value("name must not be blank"));

        verify(jobs, never()).submit(any());
    }

    @Test
    void deleteCancelsTheOwnersJob() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(JobStatus.RUNNING, null)));

        when(jobs.cancel("j-1"))
            .thenReturn(job(JobStatus.CANCELLED, null));

        mvc.perform(delete("/api/jobs/j-1").with(member()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(jobs).cancel("j-1");
    }

    @Test
    void cancellingAnotherUsersJobIsNotFound() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(JobStatus.RUNNING, null)));

        mvc.perform(delete("/api/jobs/j-1").with(anotherMember()))
            .andExpect(status().isNotFound());

        verify(jobs, never()).cancel("j-1");
    }

    @Test
    void adminCanCancelAnotherUsersJob() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(JobStatus.RUNNING, null)));

        when(jobs.cancel("j-1"))
            .thenReturn(job(JobStatus.CANCELLED, null));

        mvc.perform(delete("/api/jobs/j-1").with(admin()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.status").value("CANCELLED"));

        verify(jobs).cancel("j-1");
    }

    @Test
    void cancellingAFinishedJobIsAConflict() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(JobStatus.DONE, null)));

        when(jobs.cancel("j-1"))
            .thenThrow(new ConflictException(
                "Job j-1 cannot go from DONE to CANCELLED"
            ));

        mvc.perform(delete("/api/jobs/j-1").with(member()))
            .andExpect(status().isConflict())
            .andExpect(jsonPath("$.detail")
                .value("Job j-1 cannot go from DONE to CANCELLED"));
    }

    @Test
    void returnsOneJobOr404() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(
                JobStatus.RUNNING,
                new MachineRef("m-1", "labo-pc-12", "GPU")
            )));

        when(jobs.findById("ghost"))
            .thenReturn(Optional.empty());

        mvc.perform(get("/api/jobs/j-1").with(member()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.machine.name")
                .value("labo-pc-12"));

        mvc.perform(get("/api/jobs/ghost").with(member()))
            .andExpect(status().isNotFound())
            .andExpect(jsonPath("$.detail")
                .value("Job not found: ghost"));
    }

    @Test
    void memberCannotReadAnotherUsersJob() throws Exception {

        when(jobs.findById("j-1"))
            .thenReturn(Optional.of(job(JobStatus.RUNNING, null)));

        mvc.perform(get("/api/jobs/j-1").with(anotherMember()))
            .andExpect(status().isNotFound());
    }

    @Test
    void listsOnlyTheAuthenticatedMembersJobs() throws Exception {

        when(jobs.findByQuery(
            new JobQuery(JobStatus.PENDING, "u-1")
        )).thenReturn(List.of(job(JobStatus.PENDING, null)));

        when(jobs.findByQuery(
            new JobQuery(null, "u-1")
        )).thenReturn(List.of(job(JobStatus.PENDING, null)));

        mvc.perform(get("/api/jobs")
                .with(member())
                .param("status", "PENDING"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value("j-1"));

        mvc.perform(get("/api/jobs").with(member()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(1));

        verify(jobs).findByQuery(
            new JobQuery(JobStatus.PENDING, "u-1")
        );

        verify(jobs).findByQuery(
            new JobQuery(null, "u-1")
        );
    }

    @Test
    void adminCanFilterJobsWithoutOwnerRestriction() throws Exception {

        when(jobs.findByQuery(
            new JobQuery(JobStatus.PENDING, null)
        )).thenReturn(List.of());

        mvc.perform(get("/api/jobs")
                .with(admin())
                .param("status", "PENDING"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.length()").value(0));

        verify(jobs).findByQuery(
            new JobQuery(JobStatus.PENDING, null)
        );
    }

    @Test
    void unknownStatusFilterIsABadRequest() throws Exception {

        mvc.perform(get("/api/jobs")
                .with(member())
                .param("status", "SLEEPING"))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.detail")
                .value("Invalid value 'SLEEPING' for parameter 'status'"));
    }
}
