package com.pms.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.system.dto.RoleCreateDTO;
import com.pms.system.dto.RoleQueryDTO;
import com.pms.system.entity.*;
import com.pms.system.mapper.*;
import com.pms.system.vo.RoleVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> {

    @Autowired
    private SysRoleMapper roleMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private SysUserRoleMapper userRoleMapper;
    @Autowired
    private SysUserMapper userMapper;
    @Autowired
    private RedisUtils redisUtils;

    public Page<RoleVO> queryPage(RoleQueryDTO dto) {
        if (dto == null) {
            dto = new RoleQueryDTO();
        }
        LambdaQueryWrapper<SysRole> wrapper = new LambdaQueryWrapper<>();
        if (dto.getRoleName() != null && !dto.getRoleName().isEmpty()) {
            wrapper.like(SysRole::getRoleName, dto.getRoleName());
        }
        if (dto.getRoleKey() != null && !dto.getRoleKey().isEmpty()) {
            wrapper.like(SysRole::getRoleKey, dto.getRoleKey());
        }
        if (dto.getStatus() != null) {
            wrapper.eq(SysRole::getStatus, dto.getStatus());
        }
        wrapper.orderByAsc(SysRole::getRoleSort);
        Page<SysRole> page = new Page<>(dto.getPageNum(), dto.getPageSize());
        Page<SysRole> rolePage = roleMapper.selectPage(page, wrapper);
        return (Page<RoleVO>) rolePage.convert(this::convertToVO);
    }

    @Transactional(rollbackFor = Exception.class)
    public void createRole(RoleCreateDTO dto) {
        if (dto == null) {
            throw new BusinessException("参数不能为空");
        }
        SysRole existRole = roleMapper.selectOne(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleKey, dto.getRoleKey()));
        if (existRole != null) {
            throw new BusinessException("角色标识已存在");
        }
        SysRole role = new SysRole();
        BeanUtil.copyProperties(dto, role);
        if (role.getStatus() == null) {
            role.setStatus(0);
        }
        roleMapper.insert(role);
        assignMenus(role.getId(), dto.getMenuIds());
        redisUtils.delete(Constants.SYS_ROLE_KEY + role.getId());
        log.info("Role created: {}", role.getRoleName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateRole(RoleCreateDTO dto) {
        if (dto == null || dto.getRoleKey() == null) {
            throw new BusinessException("参数不能为空");
        }
        SysRole role = roleMapper.selectById(dto.getRoleKey());
        if (role == null) {
            throw new BusinessException("角色不存在");
        }
        BeanUtil.copyProperties(dto, role);
        roleMapper.updateById(role);
        roleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, role.getId()));
        assignMenus(role.getId(), dto.getMenuIds());
        redisUtils.delete(Constants.SYS_ROLE_KEY + role.getId());
        log.info("Role updated: {}", role.getRoleName());
    }

    public void assignMenus(Long roleId, List<Long> menuIds) {
        if (roleId == null) {
            return;
        }
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                SysRoleMenu roleMenu = new SysRoleMenu();
                roleMenu.setRoleId(roleId);
                roleMenu.setMenuId(menuId);
                roleMenuMapper.insert(roleMenu);
            }
        }
    }

    public List<SysUser> getAssignedUsers(Long roleId) {
        if (roleId == null) {
            return null;
        }
        List<SysUserRole> userRoles = userRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getRoleId, roleId));
        if (userRoles == null || userRoles.isEmpty()) {
            return null;
        }
        List<Long> userIds = userRoles.stream().map(SysUserRole::getUserId).collect(Collectors.toList());
        return userMapper.selectBatchIds(userIds);
    }

    public RoleVO getById(Long roleId) {
        if (roleId == null) {
            return null;
        }
        SysRole role = roleMapper.selectById(roleId);
        return convertToVO(role);
    }

    private RoleVO convertToVO(SysRole role) {
        if (role == null) {
            return null;
        }
        RoleVO vo = new RoleVO();
        BeanUtil.copyProperties(role, vo);
        return vo;
    }
}