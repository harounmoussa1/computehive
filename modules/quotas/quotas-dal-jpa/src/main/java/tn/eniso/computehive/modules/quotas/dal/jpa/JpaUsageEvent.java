package tn.eniso.computehive.modules.quotas.dal.jpa;
import jakarta.persistence.*;
import java.time.Instant;
import tn.eniso.computehive.modules.quotas.infra.UsageEvent;
@Entity @Table(schema="quotas", name="usage_history")
class JpaUsageEvent {
 @Id @Column(name="job_id", length=64) String jobId;
 @Column(name="user_id", nullable=false) String userId;
 @Column(name="user_name") String userName;
 @Column(name="gpu", nullable=false) boolean gpu;
 @Column(name="seconds", nullable=false) long seconds;
 @Column(name="finished_at", nullable=false) Instant finishedAt;
 protected JpaUsageEvent() {}
 static JpaUsageEvent from(UsageEvent e) { var r=new JpaUsageEvent(); r.jobId=e.jobId(); r.userId=e.userId(); r.userName=e.userName(); r.gpu=e.gpu(); r.seconds=e.seconds(); r.finishedAt=e.finishedAt(); return r; }
 UsageEvent domain() { return new UsageEvent(jobId,userId,userName,gpu,seconds,finishedAt); }
}
