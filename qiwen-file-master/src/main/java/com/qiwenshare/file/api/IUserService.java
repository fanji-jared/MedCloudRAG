package com.qiwenshare.file.api;

import com.baomidou.mybatisplus.extension.service.IService;
import com.qiwenshare.common.result.RestResult;
import com.qiwenshare.file.domain.user.Role;
import com.qiwenshare.file.domain.user.UserBean;

import java.util.List;
import java.util.Map;

public interface IUserService extends IService<UserBean> {


    String getUserIdByToken(String token);


    RestResult<String> registerUser(UserBean userBean);



    UserBean findUserInfoByTelephone(String telephone);
    List<Role> selectRoleListByUserId(String userId);
    String getSaltByTelephone(String telephone);
    UserBean selectUserByTelephoneAndPassword(String username, String password);

    String getSaltByUsernameOrTelephone(String input);
    UserBean selectUserByUsernameOrTelephoneAndPassword(String input, String password);
    Map<String, Object> getUserFileStats(String userId);




}
