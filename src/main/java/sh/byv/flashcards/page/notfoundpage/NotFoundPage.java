package sh.byv.flashcards.page.notfoundpage;

import io.quarkus.qute.CheckedTemplate;
import io.quarkus.qute.TemplateInstance;
import io.quarkus.security.identity.SecurityIdentity;
import jakarta.ws.rs.NotFoundException;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import jakarta.ws.rs.ext.ExceptionMapper;
import jakarta.ws.rs.ext.Provider;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import sh.byv.flashcards.asset.AssetVersionService;
import sh.byv.flashcards.security.SecurityService;

@Slf4j
@Provider
@AllArgsConstructor
public class NotFoundPage implements ExceptionMapper<NotFoundException> {

    private final SecurityIdentity securityIdentity;
    private final SecurityService securityService;
    private final AssetVersionService assetVersionService;

    @CheckedTemplate
    public static class Templates {
        public static native TemplateInstance notFoundPage(NotFoundData data);
    }

    @Override
    public Response toResponse(final NotFoundException exception) {
        log.info("Rendering 404 page");
        final var data = new NotFoundData();
        data.authenticated = !securityIdentity.isAnonymous();
        data.userEmail = data.authenticated ? securityService.getUserEmail() : null;
        data.stylesVersion = assetVersionService.versionOf("/styles.css");
        return Response.status(Response.Status.NOT_FOUND)
                .type(MediaType.TEXT_HTML)
                .entity(Templates.notFoundPage(data))
                .build();
    }
}
