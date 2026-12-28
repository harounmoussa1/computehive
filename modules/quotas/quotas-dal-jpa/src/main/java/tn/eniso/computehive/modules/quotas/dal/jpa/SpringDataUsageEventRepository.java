package tn.eniso.computehive.modules.quotas.dal.jpa;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
interface SpringDataUsageEventRepository extends JpaRepository<JpaUsageEvent,String> {
 List<JpaUsageEvent> findByFinishedAtGreaterThanEqualAndFinishedAtLessThanOrderByFinishedAtAsc(Instant since, Instant until);
 List<JpaUsageEvent> findByUserIdAndFinishedAtGreaterThanEqualAndFinishedAtLessThanOrderByFinishedAtAsc(String userId, Instant since, Instant until);
}
