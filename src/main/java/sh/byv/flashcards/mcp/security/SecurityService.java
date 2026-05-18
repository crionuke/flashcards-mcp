package sh.byv.flashcards.mcp.security;

import sh.byv.flashcards.mcp.exception.UnauthorizedException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

@ApplicationScoped
@AllArgsConstructor
public class SecurityService {

    private final SecurityIdentity identity;
    private final JsonWebToken jwt;

    public String getUserId() {
        if (identity.isAnonymous() || identity.getPrincipal() == null) {
            throw new UnauthorizedException("User not authenticated");
        }
        return identity.getPrincipal().getName();
    }

    public String getUserEmail() {
        if (identity.isAnonymous()) {
            throw new UnauthorizedException("User not authenticated");
        }
        final String email = jwt.getClaim("email");
        return email != null ? email : "unknown";
    }
}
