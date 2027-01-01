package cn.campus.kit.mapper;

import cn.campus.kit.entity.User;
import cn.campus.kit.vo.UserVO;
import java.util.List;

public interface UserMapper {
    User find(long id);
    User findByUsername(String username);
    List<UserVO> list(String keyword, String order);
    void insert(String username, String name, String password);
    void rename(long id, String name);
    void revoke(long id);
    int setEnabled(long id, boolean enabled);
    String lockAvatar(long id);
    void updateAvatar(long id, String url);
}
