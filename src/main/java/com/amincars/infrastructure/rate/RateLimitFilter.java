package com.amincars.infrastructure.rate;

import com.amincars.infrastructure.config.AminCarsProperties;
import io.github.bucket4j.Bucket;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class RateLimitFilter extends OncePerRequestFilter {

    private final AminCarsProperties.RateLimit config;
    private final Map<String, Bucket> buckets = new ConcurrentHashMap<>();

    public RateLimitFilter(AminCarsProperties.RateLimit config) {
        this.config = config;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {
        String path = request.getRequestURI();
        String key = resolveKey(request, path);
        AminCarsProperties.RateLimit.Policy policy = resolvePolicy(path);

        Bucket bucket = buckets.computeIfAbsent(key, k -> createBucket(policy));

        if (bucket.tryConsume(1)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"RATE_LIMIT_EXCEEDED\",\"message\":\"Too many requests. Please try again later.\"}");
        }
    }

    private String resolveKey(HttpServletRequest request, String path) {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String userId = (auth != null && auth.isAuthenticated() && !"anonymousUser".equals(auth.getPrincipal()))
                ? "user:" + auth.getName()
                : "ip:" + getClientIp(request);
        return path + ":" + userId;
    }

    private String getClientIp(HttpServletRequest request) {
        String xff = request.getHeader("X-Forwarded-For");
        if (xff != null && !xff.isEmpty()) {
            return xff.split(",")[0].trim();
        }
        String xri = request.getHeader("X-Real-IP");
        if (xri != null && !xri.isEmpty()) {
            return xri;
        }
        String remoteAddr = request.getRemoteAddr();
        return remoteAddr != null ? remoteAddr : "unknown";
    }

    private AminCarsProperties.RateLimit.Policy resolvePolicy(String path) {
        if (path.startsWith("/api/v1/auth/")) {
            return config.getAuth();
        } else if (path.startsWith("/api/v1/admin/")) {
            return config.getAdmin();
        } else {
            return config.getApi();
        }
    }

    private Bucket createBucket(AminCarsProperties.RateLimit.Policy policy) {
        return Bucket.builder()
                .addLimit(limit -> limit
                        .capacity(policy.getRequests())
                        .refillIntervally(policy.getRequests(), Duration.ofMinutes(policy.getDurationMinutes())))
                .build();
    }
}