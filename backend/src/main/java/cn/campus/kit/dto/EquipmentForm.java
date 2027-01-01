package cn.campus.kit.dto;

import cn.campus.kit.entity.Equipment;
import jakarta.validation.constraints.*;

public record EquipmentForm(@NotBlank @Size(max=60) String name,
        @NotBlank @Pattern(regexp="[A-Za-z0-9_-]{1,32}", message="器材编号格式有误") String code,
        @NotNull @Positive Long categoryId, @NotNull @Min(1) @Max(9999) Integer total,
        @NotBlank @Size(max=60) String location, @Size(max=500) String description) {
    public Equipment toEntity() {
        var e = new Equipment();
        e.code = code;
        e.name = name.strip();
        e.categoryId = categoryId;
        e.total = total;
        e.location = location.strip();
        e.description = description == null ? "" : description.strip();
        return e;
    }
}
