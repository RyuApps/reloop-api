package com.reloop.api.config;

import java.io.IOException;
import java.util.List;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.lang.NonNull;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

@Component
@ConditionalOnProperty(prefix = "knife4j", name = "enable", havingValue = "false", matchIfMissing = true)
public class DocsBlockFilter extends OncePerRequestFilter {

    private static final List<String> DOCS_PATHS = List.of(
            "/doc.html", "/swagger-ui.html", "/swagger-ui", "/v3/api-docs", "/v3/api-docs.yaml",
            "/webjars", "/swagger-resources"
    );

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {
        String path = request.getServletPath();
        if (DOCS_PATHS.stream().anyMatch(docsPath -> path.equals(docsPath) || path.startsWith(docsPath + "/"))) {
            response.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        filterChain.doFilter(request, response);
    }
}
