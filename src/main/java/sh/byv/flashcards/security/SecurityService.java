package sh.byv.flashcards.mcp.security;

import sh.byv.flashcards.mcp.exception.UnauthorizedException;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.enterprise.context.ApplicationScoped;
import lombok.AllArgsConstructor;
import org.eclipse.microprofile.jwt.JsonWebToken;

import java.util.Optional;

@ApplicationScoped
@AllArgsConstructor
public class SecurityService {

    private final SecurityIdentity identity;
    private final JsonWebToken jwt;

    public Optional<String> findUserId() {
        if (identity.isAnonymous() || identity.getPrincipal() == null) {
            return Optional.empty();
        }
        return Optional.of(identity.getPrincipal().getName());
    }

    public String getUserId() {
        return findUserId().orElseThrow(() -> new UnauthorizedException("User not authenticated"));
    }

    public String getUserEmail() {
        final String email = jwt.getClaim("email");
        return email != null ? email : getUserId();
    }
}
