package sh.byv.flashcards.mcp.mdc;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.exception.UnauthorizedException;
import jakarta.ws.rs.container.ContainerRequestContext;
import jakarta.ws.rs.container.ContainerRequestFilter;
import jakarta.ws.rs.container.ContainerResponseContext;
import jakarta.ws.rs.container.ContainerResponseFilter;
import jakarta.ws.rs.ext.Provider;
import lombok.AllArgsConstructor;
import org.slf4j.MDC;

import java.util.UUID;

@Provider
@AllArgsConstructor
public class MdcFilter implements ContainerRequestFilter, ContainerResponseFilter {

    private final SecurityService securityService;

    @Override
    public void filter(final ContainerRequestContext requestContext) {
        final var xRequestId = requestContext.getHeaderString("X-Request-ID");
        final var requestId = xRequestId != null ? xRequestId : requestContext.getHeaderString("Request-ID");
        final var mdcId = requestId != null ? requestId : UUID.randomUUID().toString();
        MDC.put("mdcId", mdcId);
        try {
            MDC.put("userId", securityService.getUserId());
        } catch (final UnauthorizedException ignored) {
            MDC.put("userId", "unauthorized");
        }
    }

    @Override
    public void filter(final ContainerRequestContext requestContext, final ContainerResponseContext responseContext) {
        MDC.clear();
    }
}
