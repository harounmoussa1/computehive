package tn.eniso.computehive.modules.diagnostics.service.impl;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Second filtre, après celui de l'agent : tout ce qui suit un secret reconnu est supprimé de la ligne. */
public final class LogSanitizer {

    private static final Pattern SECRET = Pattern.compile(
        "(?i)(bearer\\s+|authorization:\\s*basic\\s+|--(?:password|token|api-key)\\s+"
            + "|(?:password|passwd|secret|secret_key|access_key|token|api[_-]?key)[\"']?\\s*[=:]"
            + "|://(?=[^/\\s]*@))[^\\n]*"
            + "|\\b(?:hf_|ghp_|github_pat_|sk-|AKIA)[A-Za-z0-9_-]{10,}");

    private LogSanitizer() {
    }

    public static String clean(String text) {
        if (text == null) {
            return null;
        }
        return SECRET.matcher(text).replaceAll(m ->
            Matcher.quoteReplacement((m.group(1) == null ? "" : m.group(1)) + "***"));
    }
}
