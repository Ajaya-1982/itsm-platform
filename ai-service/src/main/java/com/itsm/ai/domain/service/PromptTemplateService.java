package com.itsm.ai.domain.service;

import com.itsm.common.tenant.TenantContext;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
public class PromptTemplateService {

    private final Map<String, String> templates = new ConcurrentHashMap<>();
    private static final Pattern VAR_PATTERN = Pattern.compile("\\{\\{(.+?)\\}\\}");

    public void registerTemplate(String name, String template) {
        String key = TenantContext.getRequired() + ":" + name;
        templates.put(key, template);
    }

    public String resolve(String templateName, Map<String, Object> variables) {
        String key = TenantContext.getRequired() + ":" + templateName;
        String template = templates.getOrDefault(key,
                "You are an ITSM AI assistant. {{prompt}}");

        Matcher m = VAR_PATTERN.matcher(template);
        StringBuilder sb = new StringBuilder();
        while (m.find()) {
            String varName = m.group(1);
            String value = String.valueOf(variables.getOrDefault(varName, m.group(0)));
            m.appendReplacement(sb, Matcher.quoteReplacement(value));
        }
        m.appendTail(sb);
        return sb.toString();
    }
}
