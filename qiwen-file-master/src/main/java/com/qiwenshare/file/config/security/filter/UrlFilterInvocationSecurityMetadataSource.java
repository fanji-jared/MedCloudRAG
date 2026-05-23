package com.qiwenshare.file.config.security.filter;

import org.springframework.security.access.ConfigAttribute;
import org.springframework.security.access.SecurityConfig;
import org.springframework.security.web.FilterInvocation;
import org.springframework.security.web.access.intercept.FilterInvocationSecurityMetadataSource;
import org.springframework.stereotype.Component;
import org.springframework.util.AntPathMatcher;

import javax.annotation.PostConstruct;
import java.util.*;

@Component
public class UrlFilterInvocationSecurityMetadataSource implements FilterInvocationSecurityMetadataSource {

    private final AntPathMatcher antPathMatcher = new AntPathMatcher();

    private final Map<String, List<String>> urlRoleMap = new LinkedHashMap<>();

    @PostConstruct
    public void init() {
        urlRoleMap.put("/api/admin/watermark/config/public", Arrays.asList("ROLE_ANONYMOUS"));
        urlRoleMap.put("/api/admin/system-config/public", Arrays.asList("ROLE_ANONYMOUS"));
        urlRoleMap.put("/api/admin/system-config/group/**", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/admin/**", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/user/list", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/user/delete", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/user/batchdelete", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/user/updateuser", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/user/updateuserrole", Arrays.asList("ROLE_admin"));

        urlRoleMap.put("/api/knowledge/create", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/associate", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/files/*/parse", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/files/*/enable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/files/*/disable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/files/batch/**", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/files/*", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/enable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/disable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/batch/enable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/batch/disable", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/chat-config", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/permission/grant", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/permission/revoke", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*/authorize/**", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/knowledge/*", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));

        urlRoleMap.put("/api/model/config", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/model/available", Arrays.asList("ROLE_admin", "ROLE_doctor", "ROLE_patient"));
        urlRoleMap.put("/api/model/**", Arrays.asList("ROLE_admin"));
        urlRoleMap.put("/api/rag-config/**", Arrays.asList("ROLE_admin", "ROLE_doctor"));
    }

    @Override
    public Collection<ConfigAttribute> getAttributes(Object o) throws IllegalArgumentException {
        String requestUrl = ((FilterInvocation) o).getRequestUrl();
        int queryIndex = requestUrl.indexOf("?");
        if (queryIndex > 0) {
            requestUrl = requestUrl.substring(0, queryIndex);
        }

        for (Map.Entry<String, List<String>> entry : urlRoleMap.entrySet()) {
            if (antPathMatcher.match(entry.getKey(), requestUrl)) {
                return SecurityConfig.createList(entry.getValue().toArray(new String[0]));
            }
        }

        return SecurityConfig.createList("ROLE_ANONYMOUS");
    }

    @Override
    public Collection<ConfigAttribute> getAllConfigAttributes() {
        return null;
    }

    @Override
    public boolean supports(Class<?> aClass) {
        return true;
    }
}
