package sh.byv.flashcards.mcp.waitlist;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

record WaitlistMeRequest(
        @NotBlank @Size(max = 64) String type
) {}