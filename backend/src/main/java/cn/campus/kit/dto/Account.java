package cn.campus.kit.dto;

import jakarta.validation.constraints.*;

public final class Account {
    private Account() {}

    public record Register(
        @NotBlank @Pattern(regexp = "[a-zA-Z0-9_]{4,24}", message = "用户名为4至24位字母、数字或下划线") String username,
        @NotBlank @Size(max=30, message="姓名最多30字") String name,
        @NotBlank @Pattern(regexp = "[ -~]{8,32}", message = "密码需为8至32位英文字符、数字或符号") String password) {}

    public record Login(@NotBlank @Size(max=24) String username, @NotBlank @Size(max=32) String password) {}
    public record Profile(@NotBlank @Size(max=30) String name) {}
    public record Status(@NotNull Boolean enabled) {}
}
