package cn.campus.kit.vo;

import cn.campus.kit.entity.User;

public record UserVO(long id, String username, String name, int role, boolean enabled, String avatarUrl) {
    public static UserVO of(User user) {
        return new UserVO(user.id(), user.username(), user.name(), user.role(), user.enabled(), user.avatarUrl());
    }
}
