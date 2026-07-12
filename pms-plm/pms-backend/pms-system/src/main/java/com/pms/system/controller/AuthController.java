package com.pms.system.controller;

import com.pms.common.constant.Constants;
import com.pms.common.model.Result;
import com.pms.system.dto.UserLoginDTO;
import com.pms.system.service.impl.AuthServiceImpl;
import com.pms.system.vo.LoginVO;
import com.pms.system.vo.RouterVO;
import com.pms.system.vo.UserInfoVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import javax.validation.Valid;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@Tag(name = "认证管理")
public class AuthController {

    @Autowired
    private AuthServiceImpl authService;

    @PostMapping("/login")
    @Operation(summary = "用户登录")
    public Result<LoginVO> login(@Valid @RequestBody UserLoginDTO dto) {
        if (dto == null) {
            return Result.fail("登录参数不能为空");
        }
        LoginVO loginVO = authService.login(dto);
        return Result.success(loginVO);
    }

    @PostMapping("/logout")
    @Operation(summary = "用户退出")
    public Result<Void> logout(HttpServletRequest request) {
        String token = request.getHeader(Constants.TOKEN_HEADER);
        if (token != null && token.startsWith(Constants.TOKEN_PREFIX)) {
            token = token.substring(Constants.TOKEN_PREFIX.length());
        }
        authService.logout(token);
        return Result.success();
    }

    @GetMapping("/user/info")
    @Operation(summary = "获取用户信息")
    public Result<UserInfoVO> getUserInfo(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        UserInfoVO vo = authService.getUserInfo(userId);
        return vo != null ? Result.success(vo) : Result.fail("用户不存在");
    }

    @GetMapping("/user/routers")
    @Operation(summary = "获取路由")
    public Result<List<RouterVO>> getRouters(@RequestParam(required = false) Long userId) {
        if (userId == null) {
            return Result.fail("用户ID不能为空");
        }
        List<RouterVO> routers = authService.getRouters(userId);
        return Result.success(routers);
    }

    @GetMapping("/captcha")
    @Operation(summary = "获取验证码")
    public Result<Map<String, Object>> captcha() {
        Map<String, Object> captcha = authService.captcha();
        return Result.success(captcha);
    }
}