package com.pms.framework.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.HashSet;

@Slf4j
@Service
public class UserDetailsServiceImpl implements UserDetailsService {

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (username == null || username.trim().isEmpty()) {
            throw new UsernameNotFoundException("用户名不能为空");
        }
        log.warn("UserDetailsServiceImpl: Please implement actual user loading logic for user: {}", username);
        LoginUser loginUser = new LoginUser();
        LoginUser.UserInfo userInfo = new LoginUser.UserInfo();
        userInfo.setUsername(username);
        loginUser.setUser(userInfo);
        loginUser.setPermissions(new HashSet<>());
        return loginUser;
    }
}