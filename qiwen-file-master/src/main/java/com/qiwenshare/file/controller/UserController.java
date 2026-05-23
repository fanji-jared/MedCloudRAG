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
import com.qiwenshare.file.domain.StorageBean;
import com.qiwenshare.file.domain.UpgradeRequest;
import com.qiwenshare.file.domain.UserLoginInfo;
import com.qiwenshare.file.domain.user.UserBean;
import com.qiwenshare.file.dto.user.RegisterDTO;
import com.qiwenshare.file.mapper.StorageMapper;
import com.qiwenshare.file.mapper.UpgradeRequestMapper;
import com.qiwenshare.file.mapper.UserFileMapper;
import com.qiwenshare.file.service.SystemConfigService;
import com.qiwenshare.file.vo.user.UserLoginVo;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.web.bind.annotation.*;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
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
    @Resource
    SystemConfigService systemConfigService;
    @Resource
    StorageMapper storageMapper;
    @Resource
    UserFileMapper userFileMapper;
    @Resource
    UpgradeRequestMapper upgradeRequestMapper;

    public static Map<String, String> verificationCodeMap = new HashMap<>();


    public static final String CURRENT_MODULE = "用户管理";

    @Operation(summary = "检查注册是否开放", description = "检查系统是否允许用户注册", tags = {"user"})
    @GetMapping("/registration-open")
    @ResponseBody
    public RestResult<Boolean> checkRegistrationOpen() {
        try {
            String openStr = systemConfigService.getConfigValue("system", "registration_open");
            boolean isOpen = !"false".equalsIgnoreCase(openStr);
            return RestResult.success().data(isOpen);
        } catch (Exception e) {
            return RestResult.success().data(true);
        }
    }

    @Operation(summary = "用户注册", description = "注册账号", tags = {"user"})
    @PostMapping(value = "/register")
    @MyLog(operation = "用户注册", module = CURRENT_MODULE)
    @ResponseBody
    public RestResult<String> addUser(@Valid @RequestBody RegisterDTO registerDTO, HttpServletRequest request) {
        try {
            String openStr = systemConfigService.getConfigValue("system", "registration_open");
            if ("false".equalsIgnoreCase(openStr)) {
                return RestResult.fail().message("系统当前未开放注册");
            }
        } catch (Exception e) {
            // ignore
        }

        RestResult<String> restResult = null;
        UserBean userBean = new UserBean();
        BeanUtil.copyProperties(registerDTO, userBean);
        restResult = userService.registerUser(userBean);

        return restResult;
    }

    @Operation(summary = "用户登录", description = "用户登录认证后才能进入系统，支持用户名或手机号登录", tags = {"user"})
    @GetMapping("/login")
    @MyLog(operation = "用户登录", module = CURRENT_MODULE)
    @ResponseBody
    public RestResult<UserLoginVo> userLogin(
            @Parameter(description = "用户名或手机号") String telephone,
            @Parameter(description = "登录密码") String password,
            HttpServletRequest request) {
        RestResult<UserLoginVo> restResult = new RestResult<UserLoginVo>();

        String salt = userService.getSaltByUsernameOrTelephone(telephone);
        if (StringUtils.isEmpty(salt)) {
            return RestResult.fail().message("用户名/手机号或密码错误！");
        }

        String hashPassword = HashUtils.hashHex("MD5", password, salt, 1024);
        UserBean result = userService.selectUserByUsernameOrTelephoneAndPassword(telephone, hashPassword);
        if (result == null) {
            return RestResult.fail().message("用户名/手机号或密码错误！");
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
        UserBean sessionUserBean = userService.findUserInfoByTelephone(result.getTelephone());
        if (sessionUserBean.getAvailable() != null && sessionUserBean.getAvailable() == 0) {
            return RestResult.fail().message("用户已被禁用");
        }

        sessionUserBean.setLastLoginTime(DateUtil.getCurrentTime());
        String clientIp = getClientIp(request);
        sessionUserBean.setLastLoginIp(clientIp);
        userService.updateById(sessionUserBean);

        UserLoginInfo userLoginInfo = new UserLoginInfo();
        userLoginInfo.setUserId(sessionUserBean.getUserId());
        userLoginInfo.setUserloginDate(DateUtil.getCurrentTime());
        userLoginInfo.setLoginIp(clientIp);
        userLoginInfo.setDevice(request.getHeader("User-Agent"));
        userLoginInfoService.save(userLoginInfo);

        UserLoginVo userLoginVo = new UserLoginVo();
        BeanUtil.copyProperties(sessionUserBean, userLoginVo);
        userLoginVo.setToken("Bearer " + token);

        StorageBean storageBean = storageMapper.selectOne(
                new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getUserId, sessionUserBean.getUserId()));
        if (storageBean != null && storageBean.getTotalStorageSize() != null) {
            userLoginVo.setStorageQuota(storageBean.getTotalStorageSize() * 1024 * 1024);
        } else {
            userLoginVo.setStorageQuota(10737418240L);
        }
        Long usedSize = userFileMapper.selectStorageSizeByUserId(sessionUserBean.getUserId());
        userLoginVo.setUsedStorage(usedSize != null ? usedSize : 0L);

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
            UserBean user = userService.getById(userId);
            BeanUtil.copyProperties(user, userLoginVo);
            if (StringUtils.isEmpty(user.getWxOpenId())) {
                userLoginVo.setHasWxAuth(false);
            } else {
                userLoginVo.setHasWxAuth(true);
            }

            StorageBean storageBean = storageMapper.selectOne(
                    new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getUserId, userId));
            if (storageBean != null && storageBean.getTotalStorageSize() != null) {
                userLoginVo.setStorageQuota(storageBean.getTotalStorageSize() * 1024 * 1024);
            } else {
                userLoginVo.setStorageQuota(10737418240L);
            }
            Long usedSize = userFileMapper.selectStorageSizeByUserId(userId);
            userLoginVo.setUsedStorage(usedSize != null ? usedSize : 0L);

            return RestResult.success().data(userLoginVo);

        } else {
            return RestResult.fail().message("用户暂未登录");
        }

    }

    @Operation(summary = "获取用户存储信息", description = "获取当前用户的存储配额和使用情况", tags = {"user"})
    @GetMapping("/storage-info")
    @ResponseBody
    public RestResult<Map<String, Object>> getUserStorageInfo() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();
        Map<String, Object> result = new HashMap<>();

        StorageBean storageBean = storageMapper.selectOne(
                new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getUserId, userId));
        long totalQuota;
        if (storageBean != null && storageBean.getTotalStorageSize() != null) {
            totalQuota = storageBean.getTotalStorageSize() * 1024 * 1024;
        } else {
            totalQuota = 10737418240L;
        }
        Long usedSize = userFileMapper.selectStorageSizeByUserId(userId);
        long usedStorage = usedSize != null ? usedSize : 0L;

        result.put("totalQuota", totalQuota);
        result.put("usedStorage", usedStorage);
        result.put("freeStorage", totalQuota - usedStorage);
        result.put("usagePercentage", totalQuota > 0 ? Math.round((double) usedStorage / totalQuota * 10000.0) / 100.0 : 0);

        return RestResult.success().data(result);
    }

    @Operation(summary = "获取用户文件统计", description = "获取当前用户的文件统计数据", tags = {"user"})
    @GetMapping("/file-stats")
    @ResponseBody
    public RestResult<Map<String, Object>> getUserFileStats() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();
        Map<String, Object> result = userService.getUserFileStats(userId);
        return RestResult.success().data(result);
    }

    @Operation(summary = "获取登录记录", description = "获取当前用户的最近登录记录", tags = {"user"})
    @GetMapping("/login-history")
    @ResponseBody
    public RestResult<List<UserLoginInfo>> getLoginHistory(
            @RequestParam(required = false, defaultValue = "10") Integer limit) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();
        LambdaQueryWrapper<UserLoginInfo> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserLoginInfo::getUserId, userId);
        wrapper.orderByDesc(UserLoginInfo::getUserloginDate);
        wrapper.last("LIMIT " + Math.min(limit, 50));
        List<UserLoginInfo> loginHistory = userLoginInfoService.list(wrapper);

        return RestResult.success().data(loginHistory);
    }

    @Operation(summary = "登出系统", description = "登出当前账号", tags = {"user"})
    @PostMapping("/logout")
    @ResponseBody
    public RestResult<Void> logoutSystem() {
        return RestResult.success();
    }

    @Operation(summary = "提交升级申请", description = "用户提交存储空间升级申请", tags = {"user"})
    @PostMapping("/upgrade-request")
    @ResponseBody
    public RestResult<Void> submitUpgradeRequest(@RequestBody Map<String, Object> request) {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        String userId = jwtUser.getUserId();

        LambdaQueryWrapper<UpgradeRequest> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(UpgradeRequest::getUserId, userId);
        pendingWrapper.eq(UpgradeRequest::getStatus, "pending");
        Long pendingCount = upgradeRequestMapper.selectCount(pendingWrapper);
        if (pendingCount > 0) {
            return RestResult.fail().message("您已有待审核的升级申请，请等待管理员处理");
        }

        // 校验申请配额不得小于当前配额
        StorageBean storageBean = storageMapper.selectOne(
                new LambdaQueryWrapper<StorageBean>().eq(StorageBean::getUserId, userId));
        long currentQuotaGB;
        if (storageBean != null && storageBean.getTotalStorageSize() != null) {
            currentQuotaGB = storageBean.getTotalStorageSize() / 1024;
        } else {
            currentQuotaGB = 10;
        }
        int targetSizeGB = request.get("targetSizeGB") != null ? Integer.parseInt(request.get("targetSizeGB").toString()) : 10;
        if (targetSizeGB < currentQuotaGB) {
            return RestResult.fail().message("申请配额不能小于当前配额 " + currentQuotaGB + " GB");
        }

        UpgradeRequest upgradeRequest = new UpgradeRequest();
        upgradeRequest.setUserId(userId);
        upgradeRequest.setCurrentQuota(request.get("currentQuota") != null ? Long.parseLong(request.get("currentQuota").toString()) : 0L);
        upgradeRequest.setTargetSizeGB(targetSizeGB);
        upgradeRequest.setReason(request.get("reason") != null ? request.get("reason").toString() : "");
        upgradeRequest.setStatus("pending");
        upgradeRequest.setRequestTime(DateUtil.getCurrentTime());

        upgradeRequestMapper.insert(upgradeRequest);

        return RestResult.success();
    }

    @Operation(summary = "检查是否有待审核的升级申请", description = "检查当前用户是否有待审核的升级申请", tags = {"user"})
    @GetMapping("/upgrade-request/pending")
    @ResponseBody
    public RestResult<Boolean> checkPendingUpgrade() {
        JwtUser jwtUser = SessionUtil.getSession();
        if (jwtUser == null) {
            return RestResult.fail().message("用户未登录");
        }

        LambdaQueryWrapper<UpgradeRequest> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UpgradeRequest::getUserId, jwtUser.getUserId());
        wrapper.eq(UpgradeRequest::getStatus, "pending");
        Long count = upgradeRequestMapper.selectCount(wrapper);

        return RestResult.success().data(count > 0);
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

    private String getClientIp(HttpServletRequest request) {
        String ip = request.getHeader("X-Forwarded-For");
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getHeader("X-Real-IP");
        }
        if (ip == null || ip.isEmpty() || "unknown".equalsIgnoreCase(ip)) {
            ip = request.getRemoteAddr();
        }
        return ip;
    }
}
