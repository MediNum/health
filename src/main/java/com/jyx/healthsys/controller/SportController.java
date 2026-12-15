package com.jyx.healthsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.SportInfo;
import com.jyx.healthsys.service.ISportInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/sport")
public class SportController {

    @Autowired
    private ISportInfoService sportInfoService;

    /**
     * 获取所有运动信息
     */
    @GetMapping("/getAllSportInfo")
    public Unification<Map<String, Object>> getAllSportInfo() {
        List<SportInfo> sportInfos = sportInfoService.getAllSportInfos();
        Map<String, Object> result = new HashMap<>();
        result.put("sportInfos", sportInfos);
        return Unification.success(result);
    }

    /**
     * 运动信息分页列表
     */
    @GetMapping("/getSportList")
    public Unification<Map<String, Object>> getSportList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                         @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                         @RequestParam(value = "sportType", required = false) String sportType) {
        LambdaQueryWrapper<SportInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(sportType), SportInfo::getSportType, sportType);
        Page<SportInfo> page = sportInfoService.page(new Page<>(pageNo, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", page.getRecords());
        result.put("total", page.getTotal());
        return Unification.success(result);
    }

    /**
     * 新增运动信息
     */
    @PostMapping("/add")
    public Unification<Void> addSport(@RequestBody SportInfo sport) {
        boolean result = sportInfoService.addSport(sport);
        if (!result) {
            return Unification.fail("该运动类型已存在");
        }
        return Unification.success("新增成功");
    }

    /**
     * 修改运动信息
     */
    @PutMapping("/update")
    public Unification<Void> updateSport(@RequestBody SportInfo sport) {
        sportInfoService.updateSport(sport);
        return Unification.success("修改成功");
    }

    /**
     * 根据ID查询运动信息
     */
    @GetMapping("/{id}")
    public Unification<SportInfo> getSportById(@PathVariable("id") Integer id) {
        return Unification.success(sportInfoService.getSportById(id));
    }

    /**
     * 删除运动信息
     */
    @DeleteMapping("/{id}")
    public Unification<Void> deleteSportById(@PathVariable("id") Integer id) {
        sportInfoService.deletUserById(id);
        return Unification.success("删除成功");
    }
}
