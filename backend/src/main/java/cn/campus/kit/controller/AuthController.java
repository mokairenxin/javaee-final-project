package cn.campus.kit.controller;

import cn.campus.kit.common.Result;
import cn.campus.kit.dto.Account;
import cn.campus.kit.security.CurrentUser;
import cn.campus.kit.service.UserService;
import cn.campus.kit.vo.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final UserService users;
    public AuthController(UserService users) { this.users = users; }

    @PostMapping("/register")
    public Result<UserVO> register(@RequestBody @Valid Account.Register form) {
        return Result.ok(users.register(form));
    }

    @PostMapping("/login")
    public Result<LoginVO> login(@RequestBody @Valid Account.Login form) {
        return Result.ok(users.login(form));
    }

    @PostMapping("/logout")
    public Result<Void> logout() {
        users.logout();
        return Result.ok();
    }

    @GetMapping("/me")
    public Result<UserVO> profile() { return Result.ok(CurrentUser.get()); }

    @PutMapping("/me")
    public Result<UserVO> rename(@RequestBody @Valid Account.Profile form) {
        return Result.ok(users.rename(form.name()));
    }
}
