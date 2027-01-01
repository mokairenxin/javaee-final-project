package cn.campus.kit.dto;

import jakarta.validation.constraints.*;

public record CategoryForm(
    @NotBlank @Size(max=20) String name,
    @Size(max=150) String description
) {
    public CategoryForm {
        name = name == null ? null : name.strip();
        description = description == null ? "" : description.strip();
    }
}
