package com.hmdp.service.impl;

import cn.hutool.core.util.RandomUtil;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.hmdp.dto.LoginFormDTO;
import com.hmdp.dto.Result;
import com.hmdp.entity.User;
import com.hmdp.mapper.UserMapper;
import com.hmdp.service.IUserService;
import com.hmdp.utils.RegexUtils;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpSession;

import static com.hmdp.utils.SystemConstants.USER_NICK_NAME_PREFIX;

@Slf4j
@Service

public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    @Override
    public Result sendCode(String phone, HttpSession session) {
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式错误！");
        }
        String code = RandomUtil.randomNumbers(6);
        session.setAttribute("code",code);
        log.debug("发送短信验证码成功！验证码：{}",code);
        return Result.ok();
    }

    @Override
    public Result login(LoginFormDTO loginForm, HttpSession session) {
        String phone = loginForm.getPhone();
        if (RegexUtils.isPhoneInvalid(phone)) {
            return Result.fail("手机号格式错误！");
        }
        Object cacheCode = session.getAttribute("code");
        String sessionCode = loginForm.getCode();
        if (cacheCode == null || ! cacheCode.toString().equals(sessionCode)) {
            return Result.fail("验证码错误！");
        }
        User user = query().eq("phone", phone).one();
        if (user == null) {
             user = createUserWithPhone(phone);
        }
        session.setAttribute("User",user);//基于会话的认证：
        //不返回登录凭证：使用 HttpSession 是一种常见的基于会话的认证方式。
        // 用户登录后，服务器会在会话中存储用户信息，后续请求通过会话标识（如 JSESSIONID）来验证用户身份。
        //这种方式避免了客户端需要显式地管理登录凭证。
        return Result.ok();
    }

    private User createUserWithPhone(String phone) {
        User user = new User();
        user.setPhone(phone);
        user.setNickName(USER_NICK_NAME_PREFIX+RandomUtil.randomString(10));
        save(user);
        return user;
    }
}
