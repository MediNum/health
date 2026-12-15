package com.jyx.healthsys.controller;

import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.Menu;
import com.jyx.healthsys.service.IMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/menu")
public class MenuController {

    @Autowired
    private IMenuService menuService;

    /**
     * 获取全部菜单树
     */
    @GetMapping
    public Unification<List<Menu>> getAllMenu() {
        return Unification.success(menuService.getAllMenu());
    }
}
