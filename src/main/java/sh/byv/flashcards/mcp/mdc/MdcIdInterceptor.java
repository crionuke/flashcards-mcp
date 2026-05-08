package sh.byv.flashcards.mcp.mdc;

import sh.byv.flashcards.mcp.security.SecurityService;
import sh.byv.flashcards.mcp.exception.UnauthorizedException;
import jakarta.annotation.Priority;
import jakarta.interceptor.AroundInvoke;
import jakarta.interceptor.Interceptor;
import jakarta.interceptor.InvocationContext;
import lombok.AllArgsConstructor;
import org.slf4j.MDC;

import java.util.UUID;

@WithMdcId
@Interceptor
@Priority(Interceptor.Priority.PLATFORM_BEFORE)
@AllArgsConstructor
class MdcIdInterceptor {

    private final SecurityService securityService;

    @AroundInvoke
    Object intercept(final InvocationContext context) throws Exception {
        MDC.put("mdcId", UUID.randomUUID().toString());
        try {
            MDC.put("userId", securityService.getUserId());
        } catch (final UnauthorizedException ignored) {
            MDC.put("userId", "unauthorized");
        }
        try {
            return context.proceed();
        } finally {
            MDC.clear();
        }
    }
}
