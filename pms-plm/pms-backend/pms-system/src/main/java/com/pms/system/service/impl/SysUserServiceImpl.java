package com.pms.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.dto.UserCreateDTO;
import com.pms.system.dto.UserQueryDTO;
import com.pms.system.dto.UserUpdateDTO;
import com.pms.system.entity.*;
import com.pms.system.mapper.*;
import com.pms.system.vo.UserVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> {

    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysDeptMapper deptMapper;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private RedisUtils redisUtils;

    public Page<UserVO> queryPage(UserQueryDTO dto) {
        if (dto == null) {
            dto = new UserQueryDTO();
        }
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        if (dto.getUsername() != null && !dto.getUsername().isEmpty()) {
            wrapper.like(SysUser::getUsername, dto.getUsername());
        }
        if (dto.getNickname() != null && !dto.getNickname().isEmpty()) {
            wrapper.like(SysUser::getNickname, dto.getNickname());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(SysUser::getStatus, dto.getStatus());
        }
        if (dto.getDeptId() != null) {
            wrapper.eq(SysUser::getDeptId, dto.getDeptId());
        }
        wrapper.orderByDesc(SysUser::getCreateTime);
        Page<SysUser> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        Page<SysUser> userPage = userMapper.selectPage(page, wrapper);
        return (Page<UserVO>) userPage.convert(this::convertToVO);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createUser(UserCreateDTO dto) {
        if (dto == null) {
            throw new BusinessException("参数不能为空");
        }
        SysUser existUser = userMapper.selectOne(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, dto.getUsername()));
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }
        SysUser user = new SysUser();
        BeanUtil.copyProperties(dto, user);
        user.setPassword(passwordEncoder.encode(dto.getPassword()));
        if (dto.getStatus() == null) {
            user.setStatus(0);
        }
        userMapper.insert(user);
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
        redisUtils.delete(Constants.SYS_USER_KEY + user.getId());
        log.info("User created: {}", user.getUsername());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateUser(UserUpdateDTO dto) {
        if (dto == null || dto.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        SysUser user = userMapper.selectById(dto.getId());
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        BeanUtil.copyProperties(dto, user);
        userMapper.updateById(user);
        userRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (dto.getRoleIds() != null && !dto.getRoleIds().isEmpty()) {
            for (Long roleId : dto.getRoleIds()) {
                SysUserRole userRole = new SysUserRole();
                userRole.setUserId(user.getId());
                userRole.setRoleId(roleId);
                userRoleMapper.insert(userRole);
            }
        }
        redisUtils.delete(Constants.SYS_USER_KEY + user.getId());
        log.info("User updated: {}", user.getUsername());
    }

    @Transactional(rollbackFor = Exception.class)
    public void resetPassword(Long userId) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setPassword(passwordEncoder.encode(Constants.DEFAULT_PASSWORD));
        userMapper.updateById(user);
        log.info("User password reset: {}", user.getUsername());
    }

    @Transactional(rollbackFor = Exception.class)
    public void changePassword(Long userId, String oldPassword, String newPassword) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new BusinessException("原密码错误");
        }
        user.setPassword(passwordEncoder.encode(newPassword));
        userMapper.updateById(user);
        log.info("Password changed for user: {}", user.getUsername());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateStatus(Long userId, Integer status) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        SysUser user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        user.setStatus(status);
        userMapper.updateById(user);
        redisUtils.delete(Constants.SYS_USER_KEY + userId);
        log.info("User status updated: {}, status: {}", user.getUsername(), status);
    }

    public UserVO getById(Long userId) {
        if (userId == null) {
            return null;
        }
        SysUser user = userMapper.selectById(userId);
        return convertToVO(user);
    }

    private UserVO convertToVO(SysUser user) {
        if (user == null) {
            return null;
        }
        UserVO vo = new UserVO();
        BeanUtil.copyProperties(user, vo);
        if (user.getDeptId() != null) {
            SysDept dept = deptMapper.selectById(user.getDeptId());
            if (dept != null) {
                vo.setDeptName(dept.getDeptName());
            }
        }
        List<SysUserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        if (userRoles != null && !userRoles.isEmpty()) {
            List<Long> roleIds = userRoles.stream().map(SysUserRole::getRoleId).collect(Collectors.toList());
            vo.setRoleIds(roleIds);
            List<String> roleNames = new ArrayList<>();
            for (Long roleId : roleIds) {
                SysRole role = roleMapper.selectById(roleId);
                if (role != null) {
                    roleNames.add(role.getRoleName());
                }
            }
            vo.setRoleNames(roleNames);
        }
        return vo;
    }
}