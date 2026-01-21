package com.example.worldmap.logging;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;

@Component
public class RequestLoggingFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RequestLoggingFilter.class);

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        long start = System.currentTimeMillis();
        String requestId = UUID.randomUUID().toString();
        MDC.put("requestId", requestId);
        MDC.put("path", request.getRequestURI());
        MDC.put("httpMethod", request.getMethod());

        try {
            filterChain.doFilter(request, response);
        } finally {
            long duration = System.currentTimeMillis() - start;
            MDC.put("statusCode", String.valueOf(response.getStatus()));
            MDC.put("durationMs", String.valueOf(duration));

            // One clean, high-signal request summary line.
            // We keep it to API + actuator to avoid noisy static asset logs.
            String path = request.getRequestURI();
            if (path.startsWith("/api/") || path.startsWith("/actuator")) {
                String userId = MDC.get("userId");
                log.info("event=request method={} path={} status={} durationMs={} userId={}",
                        request.getMethod(),
                        path,
                        response.getStatus(),
                        duration,
                        (userId == null ? "anon" : userId));
            }
            MDC.remove("path");
            MDC.remove("httpMethod");
            MDC.remove("statusCode");
            MDC.remove("durationMs");
            MDC.remove("requestId");
            MDC.remove("userId");
        }
    }
}