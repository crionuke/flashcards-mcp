package sh.byv.flashcards.mcp.waitlist;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record WaitlistRequest(
        @NotBlank @Size(max = 64) String type,
        @Email @NotBlank @Size(max = 254) String email
) {}