package com.pms.system.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.pms.common.constant.Constants;
import com.pms.common.exception.BusinessException;
import com.pms.common.utils.RedisUtils;
import com.pms.common.utils.TreeUtils;
import com.pms.system.entity.SysMenu;
import com.pms.system.entity.SysRoleMenu;
import com.pms.system.mapper.SysMenuMapper;
import com.pms.system.mapper.SysRoleMenuMapper;
import com.pms.system.vo.MenuVO;
import com.pms.system.vo.RouterVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> {

    @Autowired
    private SysMenuMapper menuMapper;
    @Autowired
    private SysRoleMenuMapper roleMenuMapper;
    @Autowired
    private RedisUtils redisUtils;

    public List<MenuVO> getMenuTree() {
        List<SysMenu> menus = menuMapper.selectList(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 0)
                .orderByAsc(SysMenu::getSort));
        if (menus == null || menus.isEmpty()) {
            return new ArrayList<>();
        }
        List<MenuVO> menuVOs = menus.stream().map(this::convertToVO).collect(Collectors.toList());
        return buildMenuTree(menuVOs);
    }

    public List<RouterVO> getRouters(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        List<Long> menuIds = getMenuIdsByUserId(userId);
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        List<SysMenu> menus = menuMapper.selectBatchIds(menuIds).stream()
                .filter(m -> m.getStatus() != null && m.getStatus() == 0)
                .collect(Collectors.toList());
        return buildRouters(menus, 0L);
    }

    public List<String> getPermsByUserId(Long userId) {
        if (userId == null) {
            return new ArrayList<>();
        }
        return menuMapper.selectPermsByUserId(userId);
    }

    private List<Long> getMenuIdsByUserId(Long userId) {
        List<SysRoleMenu> roleMenus = roleMenuMapper.selectList(null);
        return roleMenus.stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());
    }

    private List<RouterVO> buildRouters(List<SysMenu> menus, Long parentId) {
        List<RouterVO> routers = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (menu.getParentId() != null && menu.getParentId().equals(parentId)) {
                RouterVO router = new RouterVO();
                router.setName(menu.getMenuName());
                router.setPath(menu.getPath());
                router.setComponent(menu.getComponent());
                RouterVO.Meta meta = new RouterVO.Meta();
                meta.setTitle(menu.getMenuName());
                meta.setIcon(menu.getIcon());
                router.setMeta(meta);
                List<RouterVO> children = buildRouters(menus, menu.getId());
                if (!children.isEmpty()) {
                    router.setChildren(children);
                }
                routers.add(router);
            }
        }
        return routers;
    }

    @Transactional(rollbackFor = Exception.class)
    public void createMenu(SysMenu menu) {
        if (menu == null) {
            throw new BusinessException("参数不能为空");
        }
        menuMapper.insert(menu);
        redisUtils.delete(Constants.SYS_MENU_KEY);
        log.info("Menu created: {}", menu.getMenuName());
    }

    @Transactional(rollbackFor = Exception.class)
    public void updateMenu(SysMenu menu) {
        if (menu == null || menu.getId() == null) {
            throw new BusinessException("参数不能为空");
        }
        menuMapper.updateById(menu);
        redisUtils.delete(Constants.SYS_MENU_KEY);
        log.info("Menu updated: {}", menu.getMenuName());
    }

    private List<MenuVO> buildMenuTree(List<MenuVO> menuVOs) {
        List<MenuVO> roots = menuVOs.stream().filter(m -> m.getParentId() == null || m.getParentId() == 0L).collect(Collectors.toList());
        for (MenuVO root : roots) {
            fillChildren(root, menuVOs);
        }
        return roots;
    }

    private void fillChildren(MenuVO parent, List<MenuVO> all) {
        List<MenuVO> children = all.stream().filter(m -> parent.getId().equals(m.getParentId())).collect(Collectors.toList());
        if (!children.isEmpty()) {
            parent.setChildren(children);
            for (MenuVO child : children) {
                fillChildren(child, all);
            }
        }
    }

    private MenuVO convertToVO(SysMenu menu) {
        if (menu == null) {
            return null;
        }
        MenuVO vo = new MenuVO();
        BeanUtil.copyProperties(menu, vo);
        return vo;
    }
}