package sh.byv.flashcards.mcp.waitlist;

import sh.byv.flashcards.mcp.security.SecurityService;
import jakarta.annotation.security.PermitAll;
import jakarta.annotation.security.RolesAllowed;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.validation.Valid;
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
    @PermitAll
    public Response register(@Valid WaitlistRequest request) {
        waitlistService.register(request.type(), request.email());
        return Response.status(Response.Status.CREATED).build();
    }

    @POST
    @Path("/me")
    @RolesAllowed("**")
    public Response registerMe(@Valid WaitlistMeRequest request) {
        String email = securityService.getUserEmail();
        waitlistService.register(request.type(), email);
        return Response.status(Response.Status.CREATED).build();
    }
}
