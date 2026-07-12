package com.pms.system.service.impl;

import cn.hutool.core.util.IdUtil;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.JwtUtils;
import com.pms.common.utils.RedisUtils;
import com.pms.framework.security.LoginUser;
import com.pms.system.dto.UserLoginDTO;
import com.pms.system.entity.SysUser;
import com.pms.system.mapper.SysUserMapper;
import com.pms.system.vo.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class AuthServiceImpl {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysMenuServiceImpl menuService;
    @Autowired
    private JwtUtils jwtUtils;
    @Autowired
    private RedisUtils redisUtils;
    @Autowired
    private AuthenticationManager authenticationManager;

    public LoginVO login(UserLoginDTO dto) {
        if (dto == null) {
            throw new BusinessException("登录参数不能为空");
        }
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(dto.getUsername(), dto.getPassword()));
        LoginUser loginUser = (LoginUser) authentication.getPrincipal();
        if (loginUser == null || loginUser.getUser() == null) {
            throw new BusinessException("用户名或密码错误");
        }
        String token = jwtUtils.generateToken(loginUser.getUserId(), loginUser.getUsername());
        loginUser.setToken(token);
        loginUser.setLoginTime(System.currentTimeMillis());
        loginUser.setExpireTime(System.currentTimeMillis() + Constants.MILLIS_DAY);
        redisUtils.set(Constants.LOGIN_TOKEN_KEY + token, loginUser, 30, TimeUnit.MINUTES);
        LoginVO loginVO = new LoginVO();
        loginVO.setToken(token);
        UserInfoVO userInfo = new UserInfoVO();
        userInfo.setId(loginUser.getUserId());
        userInfo.setUsername(loginUser.getUsername());
        userInfo.setNickname(loginUser.getUser().getNickname());
        userInfo.setAvatar(loginUser.getUser().getAvatar());
        loginVO.setUserInfo(userInfo);
        log.info("User logged in: {}", dto.getUsername());
        return loginVO;
    }

    public void logout(String token) {
        if (token != null) {
            redisUtils.delete(Constants.LOGIN_TOKEN_KEY + token);
            log.info("User logged out");
        }
    }

    public UserInfoVO getUserInfo(Long userId) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        UserInfoVO vo = new UserInfoVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        vo.setNickname(user.getNickname());
        vo.setEmail(user.getEmail());
        vo.setPhone(user.getPhone());
        vo.setAvatar(user.getAvatar());
        vo.setDeptId(user.getDeptId());
        List<String> perms = menuService.getPermsByUserId(userId);
        vo.setPermissions(perms != null ? perms : new ArrayList<>());
        return vo;
    }

    public List<RouterVO> getRouters(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        return menuService.getRouters(userId);
    }

    public Map<String, Object> captcha() {
        String captchaKey = IdUtil.simpleUUID();
        String captchaCode = IdUtil.randomUUID().substring(0, 4);
        redisUtils.set(Constants.CAPTCHA_CODE_KEY + captchaKey, captchaCode, 2, TimeUnit.MINUTES);
        Map<String, Object> result = new HashMap<>();
        result.put("captchaKey", captchaKey);
        result.put("captchaCode", captchaCode);
        return result;
    }
}