package sh.byv.flashcards.waitlist;

import io.quarkus.security.Authenticated;
import sh.byv.flashcards.security.SecurityService;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.ws.rs.Consumes;
import jakarta.ws.rs.POST;
import jakarta.ws.rs.Path;
import jakarta.ws.rs.core.MediaType;
import jakarta.ws.rs.core.Response;
import lombok.AllArgsConstructor;

@Path("/api/waitlist")
@Consumes(MediaType.APPLICATION_JSON)
@ApplicationScoped
@AllArgsConstructor
public class WaitlistResource {

    private final WaitlistService waitlistService;
    private final SecurityService securityService;

    @POST
    @Authenticated
    public Response register() {
        final String email = securityService.getUserEmail();
        waitlistService.register(email);
        return Response.status(Response.Status.CREATED).build();
    }
}
