package cn.campus.kit.controller;

import cn.campus.kit.common.*;
import cn.campus.kit.dto.Account;
import cn.campus.kit.security.AdminOnly;
import cn.campus.kit.service.UserService;
import cn.campus.kit.vo.UserVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@AdminOnly
@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService users;
    public UserController(UserService users) { this.users = users; }

    @GetMapping
    public Result<PageResult<UserVO>> list(@RequestParam(defaultValue = "1") int pageNum,
            @RequestParam(defaultValue = "10") int pageSize, @RequestParam(required=false) String keyword,
            @RequestParam(defaultValue = "desc") String order) {
        return Result.ok(users.list(pageNum, pageSize, keyword, order));
    }

    @PutMapping("/{id}/status")
    public Result<Void> toggle(@PathVariable long id, @RequestBody @Valid Account.Status form) {
        users.setEnabled(id, form.enabled());
        return Result.ok();
    }
}
