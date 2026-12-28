package tn.eniso.computehive.modules.dashboard.service.api;

import tn.eniso.computehive.modules.dashboard.infra.DashboardSnapshot;
import tn.eniso.computehive.modules.dashboard.infra.JobDetails;
import tn.eniso.computehive.modules.dashboard.infra.MemberDashboardSnapshot;

/**
 * Façade du module dashboard : son unique contrat public.
 *
 * <p>Le module ne possède aucune donnée : il lit les façades de jobs, machines, quotas et scheduling, et compose
 * ce qu'affiche la page. Il ne modifie rien ; soumettre ou annuler un job passe par l'API de jobs.</p>
 */
public interface DashboardModule {

    /** Vue d'ensemble : compteurs, machines, jobs récents, classement des consommations. */
    DashboardSnapshot snapshot();

    /** Statistiques et jobs du seul utilisateur identifié par userId. */
    MemberDashboardSnapshot memberSnapshot(String userId);

    /**
     * Un job et l'historique de ses tentatives.
     *
     * @throws tn.eniso.computehive.core.infra.exception.NotFoundException si le job est inconnu
     */
    JobDetails jobDetails(String jobId);
    /** Usage events, with a null userId for the administrator view. */
    java.util.List<tn.eniso.computehive.modules.quotas.infra.UsageEvent> usageHistory(String userId, int days);
}
