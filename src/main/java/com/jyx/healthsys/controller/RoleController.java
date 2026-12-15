package com.jyx.healthsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.Role;
import com.jyx.healthsys.service.IRoleService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/role")
public class RoleController {

    @Autowired
    private IRoleService roleService;

    /**
     * 角色分页列表
     */
    @GetMapping("/list")
    public Unification<Map<String, Object>> getRoleList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                        @RequestParam(value = "roleName", required = false) String roleName) {
        LambdaQueryWrapper<Role> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(roleName), Role::getRoleName, roleName);
        Page<Role> page = roleService.page(new Page<>(pageNo, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", page.getRecords());
        result.put("total", page.getTotal());
        return Unification.success(result);
    }

    /**
     * 查询所有角色
     */
    @GetMapping("/all")
    public Unification<List<Role>> getAllRoleList() {
        return Unification.success(roleService.list());
    }

    /**
     * 新增角色
     */
    @PostMapping
    public Unification<Void> addRole(@RequestBody Role role) {
        boolean result = roleService.addRole(role);
        if (!result) {
            return Unification.fail("角色名称已存在");
        }
        return Unification.success("新增成功");
    }

    /**
     * 修改角色
     */
    @PutMapping
    public Unification<Void> updateRole(@RequestBody Role role) {
        roleService.updateRole(role);
        return Unification.success("修改成功");
    }

    /**
     * 根据ID查询角色
     */
    @GetMapping("/{id}")
    public Unification<Role> getRoleById(@PathVariable("id") Integer id) {
        return Unification.success(roleService.getRoleById(id));
    }

    /**
     * 删除角色
     */
    @DeleteMapping("/{id}")
    public Unification<Void> deleteRoleById(@PathVariable("id") Integer id) {
        roleService.deleteRoleById(id);
        return Unification.success("删除成功");
    }
}
