package cn.campus.kit.dto;

import jakarta.validation.constraints.*;

public record EquipmentQuery(
    @Size(max=100) String keyword, @Positive Long categoryId, Boolean onlyAvailable,
    @Pattern(regexp = "|id|name|available") String sort, @Pattern(regexp = "|asc|desc") String order
) {}
