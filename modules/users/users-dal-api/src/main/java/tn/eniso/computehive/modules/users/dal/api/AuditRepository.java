
package tn.eniso.computehive.modules.users.dal.api;

import tn.eniso.computehive.modules.users.infra.AuditEntry;

public interface AuditRepository {

    void save(AuditEntry entry);
}
