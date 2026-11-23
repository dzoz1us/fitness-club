package ru.mirea.fitness.backend.aspect;

import jakarta.servlet.http.HttpServletRequest;

import ru.mirea.fitness.backend.service.AuditLogService;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

@Aspect
@Component
public class AuditLogAspect {

    private static final Logger log =
            LoggerFactory.getLogger(AuditLogAspect.class);

    private final AuditLogService auditLogService;

    public AuditLogAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
    }

    @Around("""
        execution(* ru.mirea.fitness.backend..*Controller.*(..))
        """)
    public Object auditControllerRequest(
            ProceedingJoinPoint joinPoint
    ) throws Throwable {

        HttpServletRequest request = getRequest();

        if (request == null) {
            return joinPoint.proceed();
        }

        String method = request.getMethod();

        if (!isMutation(method)) {
            return joinPoint.proceed();
        }

        String path = request.getRequestURI();

        // Не записываем операции авторизации и сам журнал аудита.
        if (path.startsWith("/api/auth")
                || path.startsWith("/api/audit-logs")) {
            return joinPoint.proceed();
        }

        boolean success = false;

        try {
            Object result = joinPoint.proceed();
            success = true;
            return result;
        } finally {
            try {
                String username = getUsername();
                String action = getAction(method);
                String entityType = getEntityType(path);
                Long entityId = getEntityId(path);
                String correlationId = getCorrelationId(request);

                auditLogService.record(
                        username,
                        action,
                        entityType,
                        entityId,
                        method,
                        path,
                        success,
                        correlationId
                );
            } catch (Exception exception) {
                // Ошибка аудита не должна ломать основной API-запрос.
                log.error("Не удалось записать audit log", exception);
            }
        }
    }

    private HttpServletRequest getRequest() {
        if (RequestContextHolder.getRequestAttributes()
                instanceof ServletRequestAttributes attributes) {
            return attributes.getRequest();
        }
        return null;
    }

    private boolean isMutation(String method) {
        return "POST".equalsIgnoreCase(method)
                || "PUT".equalsIgnoreCase(method)
                || "PATCH".equalsIgnoreCase(method)
                || "DELETE".equalsIgnoreCase(method);
    }

    private String getAction(String method) {
        return switch (method.toUpperCase()) {
            case "POST" -> "CREATE";
            case "PUT", "PATCH" -> "UPDATE";
            case "DELETE" -> "DELETE";
            default -> "OTHER";
        };
    }

    private String getUsername() {
        Authentication authentication =
                SecurityContextHolder.getContext().getAuthentication();

        if (authentication == null
                || !authentication.isAuthenticated()
                || "anonymousUser".equals(authentication.getName())) {
            return "ANONYMOUS";
        }

        return authentication.getName();
    }

    private String getEntityType(String path) {
        String[] parts = path.split("/");

        for (int i = 0; i < parts.length; i++) {
            if ("api".equals(parts[i]) && i + 1 < parts.length) {
                return parts[i + 1];
            }
        }

        return "unknown";
    }

    private Long getEntityId(String path) {
        String[] parts = path.split("/");

        for (String part : parts) {
            try {
                return Long.parseLong(part);
            } catch (NumberFormatException ignored) {
                // Ищем следующий сегмент пути.
            }
        }

        return null;
    }

    private String getCorrelationId(HttpServletRequest request) {
        String value = request.getHeader("X-Correlation-ID");

        if (value == null || value.isBlank()) {
            value = request.getHeader("Correlation-ID");
        }

        return value;
    }
}