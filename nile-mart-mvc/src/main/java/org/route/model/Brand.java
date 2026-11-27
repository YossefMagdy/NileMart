package org.route.model;


import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.*;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Brand {
    @NotBlank(message = "Name can't be empty.")
    @Size(min = 2, max = 50)
    private String name;
    @NotBlank
    @Pattern(regexp = "^[a-z0-9-]+$")
    private String slug;
    @Builder.Default
    private boolean active = true;
}
