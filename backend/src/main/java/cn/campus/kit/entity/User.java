package cn.campus.kit.entity;

/** 仅在身份认证层使用，接口只输出 UserVO。 */
public record User(long id, String username, String name, int role, boolean enabled,
                   String avatarUrl, String password, int tokenVersion) {}
