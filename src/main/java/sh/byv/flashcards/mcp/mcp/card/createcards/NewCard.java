package sh.byv.flashcards.mcp.mcp.card.createcards;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record NewCard(@NotBlank @Size(max = 4000) String front, @NotBlank @Size(max = 4000) String back) {
}
