package sh.byv.flashcards.mcp.page.postsso;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.Authenticated;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.mcp.page.PageConfig;
import sh.byv.flashcards.mcp.security.SecurityService;

@Slf4j
@Path("/post-sso")
@RequestScoped
@AllArgsConstructor
public class PostSso {

    private final SecurityService securityService;
    private final PageConfig pageConfig;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance postSso(PostSsoData data);
    }

    @GET
    @Authenticated
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        final var email = securityService.getUserEmail();
        log.info("Rendering post-sso page for user: {}", email);

        final var data = new PostSsoData();
        data.authenticated = true;
        data.userEmail = email;
        data.connectorInstallUrl = pageConfig.connectorInstallUrl();
        data.mcpServerUrl = pageConfig.mcpServerUrl();
        return Templates.postSso(data);
    }
}
