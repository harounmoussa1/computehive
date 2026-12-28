package tn.eniso.computehive.modules.dashboard.ws.rest;

import tn.eniso.computehive.core.infra.exception.NotFoundException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.Authentication;
import tn.eniso.computehive.modules.dashboard.infra.DashboardSnapshot;
import tn.eniso.computehive.modules.dashboard.infra.JobDetails;
import tn.eniso.computehive.modules.dashboard.infra.MemberDashboardSnapshot;
import tn.eniso.computehive.modules.dashboard.service.api.DashboardModule;

/**
 * API du tableau de bord, lue par la page web ({@code static/index.html}) toutes les 2 s. Traduit HTTP en appels
 * de la façade {@link DashboardModule}, sans logique. Soumettre ou annuler un job passe par {@code /api/jobs}.
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final DashboardModule dashboard;

    public DashboardController(DashboardModule dashboard) {
        this.dashboard = dashboard;
    }

    @GetMapping
    public DashboardSnapshot snapshot() {
        return dashboard.snapshot();
    }

    /** Vue personnelle : aucun job, quota ou classement d'un autre utilisateur. */
    @GetMapping("/me")
    public MemberDashboardSnapshot mySnapshot(Authentication authentication) {
        return dashboard.memberSnapshot(authentication.getName());
    }

    /** Un job et ses tentatives ; {@code 404} si le job est inconnu. */
    /** Détail d'un de mes jobs, avec ses tentatives et la fin des logs de celles qui ont échoué. */
    @GetMapping("/me/jobs/{id}")
    public JobDetails myJobDetails(@PathVariable String id, Authentication authentication) {
        JobDetails details = dashboard.jobDetails(id);
        if (!details.job().owner().id().equals(authentication.getName())) {
            throw new NotFoundException("Job", id);
        }
        return details;
    }

    @GetMapping("/jobs/{id}")
    public JobDetails jobDetails(@PathVariable String id) {
        return dashboard.jobDetails(id);
    }
    /** Global history: the security chain restricts /api/dashboard/** to ADMIN except /me/**. */
    @GetMapping("/usage-history")
    public java.util.List<tn.eniso.computehive.modules.quotas.infra.UsageEvent> usageHistory(
            @org.springframework.web.bind.annotation.RequestParam(defaultValue="7") int days) {
        return dashboard.usageHistory(null, days);
    }

    @GetMapping("/me/usage-history")
    public java.util.List<tn.eniso.computehive.modules.quotas.infra.UsageEvent> myUsageHistory(
            Authentication authentication, @org.springframework.web.bind.annotation.RequestParam(defaultValue="7") int days) {
        return dashboard.usageHistory(authentication.getName(), days);
    }
}
