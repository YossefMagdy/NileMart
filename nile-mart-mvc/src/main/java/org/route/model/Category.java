package org.route.model;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Category {
    @NotBlank
    @Size(min = 2, max = 50)
    private String name;
    @NotBlank
    @Pattern(regexp = "^[a-z0-9-]+$")
    private String slug;
    @Builder.Default
    private String parentSlug = "";
    @PositiveOrZero
    @NotNull
    private Integer displayOrder;
    @Builder.Default
    private boolean active = true;
}
