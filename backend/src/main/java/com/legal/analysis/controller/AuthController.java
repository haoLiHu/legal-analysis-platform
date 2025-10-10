package com.legal.analysis.controller;

import com.legal.analysis.dto.LoginRequest;
import com.legal.analysis.dto.RegisterRequest;
import com.legal.analysis.entity.User;
import com.legal.analysis.service.UserService;
import com.legal.analysis.utils.JwtUtils;
import com.legal.analysis.utils.R;
import com.legal.analysis.vo.LoginResponse;
import com.legal.analysis.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;


@Tag(name = "认证接口", description = "用户认证相关接口")
@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtils jwtUtils;

    @Operation(summary = "用户登录", description = "用户登录获取访问令牌")
    @PostMapping("/login")
    public R<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        LoginResponse response = userService.login(request);
        return R.success("登录成功", response);
    }

    @Operation(summary = "用户注册", description = "用户注册并自动登录")
    @PostMapping("/register")
    public R<LoginResponse> register(@Valid @RequestBody RegisterRequest request) {
        LoginResponse response = userService.register(request);
        return R.success("注册成功", response);
    }

    @Operation(summary = "退出登录", description = "用户退出登录")
    @PostMapping("/logout")
    public R<String> logout() {
        return R.success("退出登录成功");
    }

    @Operation(summary = "获取用户信息", description = "获取当前登录用户的详细信息")
    @GetMapping("/userinfo")
    public R<UserInfoVO> getUserInfo(HttpServletRequest request) {
        String token = getTokenFromRequest(request);

        if (token == null || !jwtUtils.validateToken(token)) {
            return R.error("未登录或token已过期");
        }

        String username = jwtUtils.getUsernameFromToken(token);
        User user = userService.findByUsername(username);

        if (user == null) {
            return R.error("用户不存在");
        }

        UserInfoVO userInfo = new UserInfoVO(
            user.getId(),
            user.getUsername(),
            user.getEmail(),
            user.getRealName(),
            user.getPhone(),
            user.getStatus()
        );

        return R.success("获取用户信息成功", userInfo);
    }

    private String getTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}