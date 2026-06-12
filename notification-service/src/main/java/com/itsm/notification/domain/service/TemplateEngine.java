package com.itsm.notification.domain.service;

import com.itsm.notification.domain.model.NotificationTemplate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Simple FreeMarker-compatible template processor.
 * <p>
 * Replaces {@code ${variable}} placeholders with values from the
 * record context.  Also supports tenant branding variables:
 * {@code ${tenant.logo}}, {@code ${tenant.color}}, {@code ${tenant.name}}.
 * </p>
 */
@Component
public class TemplateEngine {

    private static final Logger log = LoggerFactory.getLogger(TemplateEngine.class);
    private static final Pattern VAR_PATTERN = Pattern.compile("\\$\\{(.+?)\\}");

    public String process(NotificationTemplate template, Map<String, Object> recordData,
                           Map<String, String> branding) {
        String result = template.getBodyTemplate();

        // Inject branding
        if (branding != null) {
            for (Map.Entry<String, String> entry : branding.entrySet()) {
                result = result.replace("${tenant." + entry.getKey() + "}", entry.getValue());
            }
        }

        // Inject record fields
        if (recordData != null) {
            Matcher m = VAR_PATTERN.matcher(result);
            StringBuilder sb = new StringBuilder();
            while (m.find()) {
                String varName = m.group(1);
                String value = String.valueOf(recordData.getOrDefault(varName, m.group(0)));
                m.appendReplacement(sb, Matcher.quoteReplacement(value));
            }
            m.appendTail(sb);
            result = sb.toString();
        }

        return result;
    }

    public String processSubject(NotificationTemplate template,
                                  Map<String, Object> recordData) {
        if (template.getSubjectTemplate() == null) return "";
        return processSubjectOnly(template.getSubjectTemplate(), recordData);
    }

    private String processSubjectOnly(String subject, Map<String, Object> data) {
        if (data == null) return subject;
        String result = subject;
        for (Map.Entry<String, Object> entry : data.entrySet()) {
            result = result.replace("${" + entry.getKey() + "}",
                    String.valueOf(entry.getValue()));
        }
        return result;
    }
}
