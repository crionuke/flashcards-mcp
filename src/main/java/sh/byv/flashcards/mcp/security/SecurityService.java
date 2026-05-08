package sh.byv.flashcards.mcp.security;

import sh.byv.flashcards.mcp.exception.UnauthorizedException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;

@ApplicationScoped
@AllArgsConstructor
public class SecurityService {

    private final SecurityIdentity identity;

    public String getUserId() {
        if (identity.isAnonymous() || identity.getPrincipal() == null) {
            throw new UnauthorizedException("User not authenticated");
        }
        return identity.getPrincipal().getName();
    }
}
