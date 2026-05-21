package sh.byv.flashcards.page.docs;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.annotation.security.PermitAll;
import jakarta.enterprise.context.RequestScoped;
import jakarta.ws.rs.GET;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.Produces;
import jakarta.ws.rs.core.MediaType;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.asset.AssetVersionService;
import sh.byv.flashcards.page.PageConfig;
import sh.byv.flashcards.security.SecurityService;

@Slf4j
@Path("/docs")
@RequestScoped
@AllArgsConstructor
public class Docs {

    private final SecurityIdentity securityIdentity;
    private final SecurityService securityService;
    private final PageConfig pageConfig;
    private final AssetVersionService assetVersionService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance docs(DocsData data);
    }

    @GET
    @PermitAll
    @Produces(MediaType.TEXT_HTML)
    public TemplateInstance get() {
        final var data = new DocsData();
        data.authenticated = !securityIdentity.isAnonymous();
        data.userEmail = data.authenticated ? securityService.getUserEmail() : null;
        data.mcpServerUrl = pageConfig.mcpServerUrl();
        data.stylesVersion = assetVersionService.versionOf("/styles.css");
        data.docsJsVersion = assetVersionService.versionOf("/docs.js");
        log.debug("Rendering docs page (authenticated: {})", data.authenticated);
        return Templates.docs(data);
    }
}
