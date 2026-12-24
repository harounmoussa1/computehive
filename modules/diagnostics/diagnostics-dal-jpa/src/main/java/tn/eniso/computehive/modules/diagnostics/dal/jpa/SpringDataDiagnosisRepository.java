package tn.eniso.computehive.modules.diagnostics.dal.jpa;

import tn.eniso.computehive.modules.diagnostics.infra.DiagnosisStatus;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

interface SpringDataDiagnosisRepository extends JpaRepository<JpaDiagnosis, String> {

    Optional<JpaDiagnosis> findByJobIdAndAttemptId(String jobId, long attemptId);

    Optional<JpaDiagnosis> findFirstByJobIdOrderByAttemptIdDesc(String jobId);

    @Query("""
            select d from JpaDiagnosis d
            where (d.status = :pending and d.nextAttemptAt <= :now)
               or (d.status = :running and d.lockedUntil < :now)
            order by d.createdAt
            """)
    List<JpaDiagnosis> findDue(@Param("pending") DiagnosisStatus pending, @Param("running") DiagnosisStatus running,
                               @Param("now") Instant now, Pageable page);
}
