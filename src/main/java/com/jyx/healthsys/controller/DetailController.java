package com.jyx.healthsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jyx.Data_unification.Unification;
import com.jyx.healthsys.entity.Detail;
import com.jyx.healthsys.service.IDetailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/detail")
public class DetailController {

    @Autowired
    private IDetailService detailService;

    /**
     * 根据运动类型查询运动详情
     */
    @GetMapping("/DetailInfo/{sportName}")
    public Unification<Detail> getDetailInfo(@PathVariable("sportName") String sportName) {
        List<Detail> list = detailService.getDetailInfo(sportName);
        if (list == null || list.isEmpty()) {
            return Unification.success((Detail) null);
        }
        return Unification.success(list.get(0));
    }

    /**
     * 运动详情分页列表
     */
    @GetMapping("/getDetailList")
    public Unification<Map<String, Object>> getDetailList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                          @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                          @RequestParam(value = "sportType", required = false) String sportType) {
        LambdaQueryWrapper<Detail> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(sportType), Detail::getSportType, sportType);
        Page<Detail> page = detailService.page(new Page<>(pageNo, pageSize), wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("rows", page.getRecords());
        result.put("total", page.getTotal());
        return Unification.success(result);
    }

    /**
     * 新增运动详情
     */
    @PostMapping("/addDetail")
    public Unification<Void> addDetail(@RequestBody Detail detail) {
        boolean result = detailService.addDetail(detail);
        if (!result) {
            return Unification.fail("该运动类型的详情已存在");
        }
        return Unification.success("新增成功");
    }

    /**
     * 修改运动详情
     */
    @PutMapping("/updateDetail")
    public Unification<Void> updateDetail(@RequestBody Detail detail) {
        detailService.updateDetail(detail);
        return Unification.success("修改成功");
    }

    /**
     * 根据ID查询运动详情
     */
    @GetMapping("/getDetailById/{id}")
    public Unification<Detail> getDetailById(@PathVariable("id") Integer id) {
        return Unification.success(detailService.getDetailById(id));
    }

    /**
     * 删除运动详情
     */
    @DeleteMapping("/deleteDetailById/{id}")
    public Unification<Void> deleteDetailById(@PathVariable("id") Integer id) {
        detailService.deletDetailById(id);
        return Unification.success("删除成功");
    }
}
