package com.qiwenshare.file.controller;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.qiwenshare.common.anno.MyLog;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.common.util.DateUtil;
import com.qiwenshare.common.util.HashUtils;
import com.qiwenshare.common.util.security.JwtUser;
import com.qiwenshare.common.util.security.SessionUtil;
import com.qiwenshare.file.api.IUserLoginInfoService;
import com.qiwenshare.file.api.IUserService;
import com.qiwenshare.file.component.JwtComp;
import com.qiwenshare.file.domain.UserLoginInfo;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.dto.user.RegisterDTO;
import com.qiwenshare.file.vo.user.UserLoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.validation.Valid;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;


@Tag(name = "user", description = "该接口为用户接口，主要做用户登录，注册和校验 token")
@RestController
@Slf4j
@RequestMapping("/api/user")
public class UserController {

    @Resource
    IUserService userService;
    @Resource
    IUserLoginInfoService userLoginInfoService;
    @Resource
    JwtComp jwtComp;

    public static Map<String, String> verificationCodeMap = new HashMap<>();


    public static final String CURRENT_MODULE = "用户管理";

    @Operation(summary = "用户注册", description = "注册账号", tags = {"user"})
    @PostMapping(value = "/register")
    @MyLog(operation = "用户注册", module = CURRENT_MODULE)
    @ResponseBody
    public RestResult<String> addUser(@Valid @RequestBody RegisterDTO registerDTO) {
        RestResult<String> restResult = null;
        UserBean userBean = new UserBean();
        BeanUtil.copyProperties(registerDTO, userBean);
        restResult = userService.registerUser(userBean);

        return restResult;
    }

    @Operation(summary = "用户登录", description = "用户登录认证后才能进入系统", tags = {"user"})
    @GetMapping("/login")
    @MyLog(operation = "用户登录", module = CURRENT_MODULE)
    @ResponseBody
    public RestResult<UserLoginVo> userLogin(
            @Parameter(description = "登录手机号") String telephone,
            @Parameter(description = "登录密码") String password){
        RestResult<UserLoginVo> restResult = new RestResult<UserLoginVo>();
        String salt = userService.getSaltByTelephone(telephone);
        String hashPassword = HashUtils.hashHex("MD5", password, salt, 1024);
        UserBean result = userService.selectUserByTelephoneAndPassword(telephone, hashPassword);
        if (result == null) {
            return RestResult.fail().message("手机号或密码错误！");
        }

        Map<String, Object> param = new HashMap<>();
        param.put("userId", result.getUserId());
        String token = "";
        try {
            token = jwtComp.createJWT(param);
        } catch (Exception e) {
            log.info("登录失败：{}", e);
            return RestResult.fail().message("创建token失败！");
        }
        UserBean sessionUserBean = userService.findUserInfoByTelephone(telephone);
        if (sessionUserBean.getAvailable() != null && sessionUserBean.getAvailable() == 0) {
            return RestResult.fail().message("用户已被禁用");
        }
        UserLoginVo userLoginVo = new UserLoginVo();
        BeanUtil.copyProperties(sessionUserBean, userLoginVo);
        userLoginVo.setToken("Bearer " + token);
        restResult.setData(userLoginVo);
        restResult.setSuccess(true);
        restResult.setCode(200001);
        return restResult;

    }

    @Operation(summary = "检查用户登录信息", description = "验证token的有效性", tags = {"user"})
    @GetMapping("/checkuserlogininfo")
    @ResponseBody
    public RestResult<UserLoginVo> checkUserLoginInfo(
            @RequestHeader(value = "token", required = false) String token) {
        
        if (StringUtils.isEmpty(token)) {
            return RestResult.fail().message("用户暂未登录");
        }
        
        UserLoginVo userLoginVo = new UserLoginVo();
        String userId = userService.getUserIdByToken(token);

        if (StringUtils.isNotEmpty(userId)) {
            LambdaQueryWrapper<UserLoginInfo> lambdaQueryWrapper = new LambdaQueryWrapper<>();
            lambdaQueryWrapper.eq(UserLoginInfo::getUserId, userId);
            lambdaQueryWrapper.likeRight(UserLoginInfo::getUserloginDate, DateUtil.getCurrentTime().substring(0, 10));
            userLoginInfoService.remove(lambdaQueryWrapper);
            UserLoginInfo userLoginInfo = new UserLoginInfo();
            userLoginInfo.setUserId(userId);
            userLoginInfo.setUserloginDate(DateUtil.getCurrentTime());
            userLoginInfoService.save(userLoginInfo);
            UserBean user = userService.getById(userId);
            BeanUtil.copyProperties(user, userLoginVo);
            if (StringUtils.isEmpty(user.getWxOpenId())) {
                userLoginVo.setHasWxAuth(false);
            } else {
                userLoginVo.setHasWxAuth(true);
            }
            return RestResult.success().data(userLoginVo);

        } else {
            return RestResult.fail().message("用户暂未登录");
        }

    }

    @Operation(summary = "检查微信认证", description = "检查微信认证", tags = {"user"})
    @GetMapping("/checkWxAuth")
    @ResponseBody
    public RestResult<Boolean> checkWxAuth() {
        JwtUser sessionUserBean = SessionUtil.getSession();

        if (sessionUserBean != null && !"anonymousUser".equals(sessionUserBean.getUsername())) {
            UserBean user = userService.getById(sessionUserBean.getUserId());

            if (StringUtils.isEmpty(user.getWxOpenId())) {
                return RestResult.success().data(false);
            } else {
                return RestResult.success().data(true);
            }

        } else {
            return RestResult.fail().message("用户暂未登录");
        }

    }

    @Operation(summary = "获取用户列表", description = "获取用户列表，用于授权选择", tags = {"user"})
    @GetMapping("/list")
    @ResponseBody
    public RestResult<Map<String, Object>> getUserList(
            @RequestParam(required = false, defaultValue = "1") Long currentPage,
            @RequestParam(required = false, defaultValue = "10") Long pageCount,
            @RequestParam(required = false) String keyword) {
        
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        LambdaQueryWrapper<UserBean> queryWrapper = new LambdaQueryWrapper<>();
        if (StringUtils.isNotEmpty(keyword)) {
            queryWrapper.like(UserBean::getUsername, keyword)
                    .or().like(UserBean::getTelephone, keyword)
                    .or().like(UserBean::getRealName, keyword);
        }
        queryWrapper.eq(UserBean::getAvailable, 1);
        queryWrapper.orderByDesc(UserBean::getUserId);

        Page<UserBean> page = new Page<>(currentPage, pageCount);
        Page<UserBean> resultPage = userService.page(page, queryWrapper);

        List<Map<String, Object>> userList = resultPage.getRecords().stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", user.getUserId());
            map.put("username", user.getRealName() != null ? user.getRealName() : user.getUsername());
            map.put("role", user.getRole());
            return map;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("total", resultPage.getTotal());
        result.put("list", userList);

        return RestResult.success().data(result);
    }

    @Operation(summary = "修改用户信息", description = "用户修改自己的基本信息")
    @PutMapping("/profile")
    @ResponseBody
    public RestResult<Void> updateProfile(@RequestBody Map<String, String> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        UserBean user = userService.getById(jwtUser.getUserId());
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        if (request.containsKey("realName") && request.get("realName") != null) {
            user.setRealName(request.get("realName"));
        }
        if (request.containsKey("email") && request.get("email") != null) {
            user.setEmail(request.get("email"));
        }
        if (request.containsKey("telephone") && request.get("telephone") != null) {
            user.setTelephone(request.get("telephone"));
        }
        if (request.containsKey("department") && request.get("department") != null) {
            user.setDepartment(request.get("department"));
        }
        if (request.containsKey("hospital") && request.get("hospital") != null) {
            user.setHospital(request.get("hospital"));
        }
        if (request.containsKey("intro") && request.get("intro") != null) {
            user.setIntro(request.get("intro"));
        }

        user.setModifyTime(DateUtil.getCurrentTime());
        userService.updateById(user);

        return RestResult.success();
    }

    @Operation(summary = "修改密码", description = "用户修改自己的密码")
    @PutMapping("/password")
    @ResponseBody
    public RestResult<Void> changePassword(@RequestBody Map<String, String> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String oldPassword = request.get("oldPassword");
        String newPassword = request.get("newPassword");

        if (StringUtils.isEmpty(oldPassword) || StringUtils.isEmpty(newPassword)) {
            return RestResult.fail().message("旧密码和新密码不能为空");
        }

        if (newPassword.length() < 6) {
            return RestResult.fail().message("新密码长度不能少于6位");
        }

        UserBean user = userService.getById(jwtUser.getUserId());
        if (user == null) {
            return RestResult.fail().message("用户不存在");
        }

        String oldHashPassword = HashUtils.hashHex("MD5", oldPassword, user.getSalt(), 1024);
        if (!oldHashPassword.equals(user.getPassword())) {
            return RestResult.fail().message("旧密码不正确");
        }

        String newHashPassword = HashUtils.hashHex("MD5", newPassword, user.getSalt(), 1024);
        user.setPassword(newHashPassword);
        user.setModifyTime(DateUtil.getCurrentTime());
        userService.updateById(user);

        return RestResult.success();
    }

}
