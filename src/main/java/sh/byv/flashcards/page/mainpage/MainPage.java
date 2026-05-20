package sh.byv.flashcards.mcp.page.mainpage;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.net.URI;

@Slf4j
@Path("/")
@RequestScoped
@AllArgsConstructor
public class MainPage {

    private final SecurityIdentity securityIdentity;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance mainPage(MainData data);
    }

    @GET
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public Response get() {
        if (!securityIdentity.isAnonymous()) {
            log.debug("Authenticated user on landing, redirecting to /post-sso");
            return Response.seeOther(URI.create("/post-sso")).build();
        }
        final var data = new MainData();
        data.authenticated = false;
        data.userEmail = null;
        return Response.ok(Templates.mainPage(data)).build();
    }
}
