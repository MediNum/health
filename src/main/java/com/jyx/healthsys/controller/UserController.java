package com.jyx.healthsys.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.jyx.Data_unification.Unification;
import com.jyx.config.JwtConfig;
import com.jyx.healthsys.entity.Body;
import com.jyx.healthsys.entity.BodyNotes;
import com.jyx.healthsys.entity.User;
import com.jyx.healthsys.service.IBodyNotesService;
import com.jyx.healthsys.service.IBodyService;
import com.jyx.healthsys.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    private IUserService userService;

    @Autowired
    private IBodyService bodyService;

    @Autowired
    private IBodyNotesService bodyNotesService;

    @Autowired
    private JwtConfig jwtConfig;

    /**
     * 登录
     */
    @PostMapping("/login")
    public Unification<Map<String, Object>> login(@RequestBody User user) {
        Map<String, Object> data = userService.login(user);
        if (data == null) {
            return Unification.fail("用户名或密码错误");
        }
        return Unification.success(data);
    }

    /**
     * 获取当前登录用户信息（含角色与菜单）
     */
    @GetMapping("/info")
    public Unification<Map<String, Object>> getInfo(@RequestParam(value = "token", required = false) String token,
                                                    @RequestHeader(value = "X-Token", required = false) String headerToken) {
        String realToken = StringUtils.hasText(token) ? token : headerToken;
        if (!StringUtils.hasText(realToken)) {
            return Unification.fail("token不能为空");
        }
        Map<String, Object> data = userService.getUserInfo(realToken);
        if (data == null) {
            return Unification.fail("token无效或已过期");
        }
        return Unification.success(data);
    }

    /**
     * 退出登录
     */
    @PostMapping("/logout")
    public Unification<Void> logout(@RequestHeader(value = "X-Token", required = false) String token) {
        userService.logout(token);
        return Unification.success("退出成功");
    }

    /**
     * 用户分页列表
     */
    @GetMapping("/list")
    public Unification<Map<String, Object>> getUserList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                        @RequestParam(value = "username", required = false) String username,
                                                        @RequestParam(value = "phone", required = false) String phone) {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(StringUtils.hasText(username), User::getUsername, username)
                .like(StringUtils.hasText(phone), User::getPhone, phone);
        Page<User> page = userService.page(new Page<>(pageNo, pageSize), wrapper);
        page.getRecords().forEach(u -> u.setPassword(null));
        return Unification.success(pageResult(page));
    }

    /**
     * 新增用户
     */
    @PostMapping("/add")
    public Unification<Void> addUser(@RequestBody User user) {
        boolean result = userService.addUser(user);
        if (!result) {
            return Unification.fail("用户名已存在");
        }
        return Unification.success("新增成功");
    }

    /**
     * 根据ID查询用户
     */
    @GetMapping("/{id}")
    public Unification<User> getUserById(@PathVariable("id") Integer id) {
        User user = userService.getUserById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return Unification.success(user);
    }

    /**
     * 修改用户
     */
    @PutMapping("/update")
    public Unification<Void> updateUser(@RequestBody User user) {
        userService.updateUser(user);
        return Unification.success("修改成功");
    }

    /**
     * 删除用户
     */
    @DeleteMapping("/{id}")
    public Unification<Void> deleteUser(@PathVariable("id") Integer id) {
        userService.deletUserById(id);
        return Unification.success("删除成功");
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public Unification<Void> register(@RequestBody User user) {
        Map<String, Object> result = userService.register(user);
        if (result != null && Boolean.TRUE.equals(result.get("success"))) {
            return Unification.success("注册成功");
        }
        return Unification.fail("用户名已存在");
    }

    /**
     * 获取当前登录用户ID（同时兼容 id 与 userId 两种取值）
     */
    @GetMapping("/getUserId")
    public Unification<Map<String, Object>> getUserId(@RequestHeader(value = "X-Token", required = false) String headerToken,
                                                      @RequestParam(value = "token", required = false) String token) {
        User user = parseUser(headerToken, token);
        if (user == null) {
            return Unification.fail("登录状态失效，请重新登录");
        }
        Map<String, Object> data = new HashMap<>();
        data.put("id", user.getId());
        data.put("userId", user.getId());
        return Unification.success(data);
    }

    /**
     * 获取当前登录用户的身体信息
     */
    @GetMapping("/getBodyInfo")
    public Unification<Map<String, Object>> getBodyInfo(@RequestHeader(value = "X-Token", required = false) String headerToken,
                                                        @RequestParam(value = "token", required = false) String token) {
        User user = parseUser(headerToken, token);
        if (user == null) {
            return Unification.fail("登录状态失效，请重新登录");
        }
        List<Body> bodyList = bodyService.getBodyListByUserId(user.getId());
        Map<String, Object> result = new HashMap<>();
        result.put("bodyList", bodyList);
        return Unification.success(result);
    }

    /**
     * 身体信息上传（不存在则新增，存在则更新）
     */
    @PostMapping("/BodyInformation")
    public Unification<Void> bodyInformation(@RequestBody Body body) {
        boolean inserted = bodyService.insert(body);
        return Unification.success(inserted ? "上传成功" : "更新成功");
    }

    /**
     * 身体信息历史记录上传
     */
    @PostMapping("/BodyInformationNotes")
    public Unification<Void> bodyInformationNotes(@RequestBody BodyNotes bodyNotes) {
        bodyNotes.setNotesid(null);
        if (bodyNotes.getDate() == null) {
            bodyNotes.setDate(new Date());
        }
        bodyNotesService.insert(bodyNotes);
        return Unification.success("上传成功");
    }

    /**
     * 获取指定用户/身体记录的历史身体信息
     */
    @GetMapping("/getBodyNotes/{id}")
    public Unification<List<BodyNotes>> getBodyNotes(@PathVariable("id") Integer id) {
        return Unification.success(bodyNotesService.getBodyNotes(id));
    }

    /**
     * 身体信息分页列表（管理端）
     */
    @GetMapping("/getBodyList")
    public Unification<Map<String, Object>> getBodyList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                        @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                        @RequestParam(value = "id", required = false) Integer id,
                                                        @RequestParam(value = "name", required = false) String name) {
        LambdaQueryWrapper<Body> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(id != null, Body::getId, id)
                .like(StringUtils.hasText(name), Body::getName, name);
        Page<Body> page = bodyService.page(new Page<>(pageNo, pageSize), wrapper);
        return Unification.success(pageResult(page));
    }

    /**
     * 根据ID查询身体信息
     */
    @GetMapping("/getBodyById/{id}")
    public Unification<Body> getBodyById(@PathVariable("id") Integer id) {
        return Unification.success(bodyService.getBodyById(id));
    }

    /**
     * 修改身体信息
     */
    @PutMapping("/updateBody")
    public Unification<Void> updateBody(@RequestBody Body body) {
        bodyService.updateBody(body);
        return Unification.success("修改成功");
    }

    /**
     * 删除身体信息
     */
    @DeleteMapping("/deleteBodyById/{id}")
    public Unification<Void> deleteBodyById(@PathVariable("id") Integer id) {
        bodyService.deletBodyById(id);
        return Unification.success("删除成功");
    }

    /**
     * 历史身体信息分页列表
     */
    @GetMapping("/getUserBodyList")
    public Unification<Map<String, Object>> getUserBodyList(@RequestParam(value = "pageNo", defaultValue = "1") Integer pageNo,
                                                            @RequestParam(value = "pageSize", defaultValue = "10") Integer pageSize,
                                                            @RequestParam(value = "id", required = false) Integer id,
                                                            @RequestParam(value = "name", required = false) String name) {
        LambdaQueryWrapper<BodyNotes> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(id != null, BodyNotes::getId, id)
                .like(StringUtils.hasText(name), BodyNotes::getName, name)
                .orderByDesc(BodyNotes::getDate);
        Page<BodyNotes> page = bodyNotesService.page(new Page<>(pageNo, pageSize), wrapper);
        return Unification.success(pageResult(page));
    }

    /**
     * 根据ID查询历史身体信息
     */
    @GetMapping("/getUserBodyById/{notesid}")
    public Unification<BodyNotes> getUserBodyById(@PathVariable("notesid") Integer notesid) {
        return Unification.success(bodyNotesService.getUserBodyById(notesid));
    }

    /**
     * 修改历史身体信息
     */
    @PutMapping("/updateUserBody")
    public Unification<Void> updateUserBody(@RequestBody BodyNotes bodyNotes) {
        bodyNotesService.updateUserBody(bodyNotes);
        return Unification.success("修改成功");
    }

    /**
     * 删除历史身体信息
     */
    @DeleteMapping("/deleteUserBodyById/{id}")
    public Unification<Void> deleteUserBodyById(@PathVariable("id") Integer id) {
        bodyNotesService.deleteUserBodyById(id);
        return Unification.success("删除成功");
    }

    /**
     * 修改密码
     */
    @PutMapping("/changePassword")
    public Unification<Void> changePassword(@RequestBody User user) {
        boolean result = userService.updateuser(user);
        if (!result) {
            return Unification.fail("用户名或当前密码错误");
        }
        return Unification.success("密码修改成功");
    }

    private User parseUser(String headerToken, String token) {
        String realToken = StringUtils.hasText(headerToken) ? headerToken : token;
        if (!StringUtils.hasText(realToken)) {
            return null;
        }
        try {
            return jwtConfig.parseToken(realToken, User.class);
        } catch (Exception e) {
            return null;
        }
    }

    private Map<String, Object> pageResult(Page<?> page) {
        Map<String, Object> result = new HashMap<>();
        result.put("rows", page.getRecords());
        result.put("total", page.getTotal());
        return result;
    }
}
