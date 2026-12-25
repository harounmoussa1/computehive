package tn.eniso.computehive.modules.quotas.ws.rest;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tn.eniso.computehive.modules.quotas.infra.UsageInfo;
import tn.eniso.computehive.modules.quotas.service.api.QuotasModule;

import java.util.List;

/** Consommations : données personnelles pour MEMBER, classement global pour ADMIN. */
@RestController
@RequestMapping("/api/quotas")
public class QuotasController {

    private final QuotasModule quotas;

    public QuotasController(QuotasModule quotas) {
        this.quotas = quotas;
    }

    /** Classement global ; la SecurityFilterChain réserve cette route à ADMIN. */
    @GetMapping
    public List<UsageInfo> ranking() {
        return quotas.ranking();
    }

    /** Consommation de l'utilisateur connecté. */
    @GetMapping("/me")
    public UsageInfo myUsage(Authentication authentication) {
        return quotas.usageOf(authentication.getName());
    }

    /** Consultation d'un autre utilisateur, réservée à ADMIN. */
    @GetMapping("/{userId}")
    public UsageInfo usage(@PathVariable String userId) {
        return quotas.usageOf(userId);
    }
}
