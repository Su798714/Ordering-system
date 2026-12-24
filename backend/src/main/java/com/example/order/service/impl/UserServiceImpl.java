package com.example.order.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.order.bean.Result;
import com.example.order.bean.WxSession;
import com.example.order.entity.Setting;
import com.example.order.entity.User;
import com.example.order.entity.dto.SettingDto;
import com.example.order.mapper.SettingMapper;
import com.example.order.mapper.UserMapper;
import com.example.order.service.IUserService;
import com.example.order.tool.HttpClientUtils;
import com.google.gson.Gson;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements IUserService {

    private static final Gson GSON = new Gson();

    private final SettingMapper settingMapper;

    @Value("${host}")
    private String host;

    /**
     * 默认使用微信官方接口；自动化测试时可通过配置覆盖为本地桩服务。
     */
    @Value("${wechat.jscode2session-url:https://api.weixin.qq.com/sns/jscode2session}")
    private String jscode2sessionUrl;

    public UserServiceImpl(SettingMapper settingMapper) {
        this.settingMapper = settingMapper;
    }

    @Override
    public Result login(String code, HttpServletRequest request) {
        Result result = new Result();
        result.setIsLogin(false);
        if (code == null || code.isBlank()) {
            return result;
        }

        List<Setting> settings = settingMapper.selectAll();
        SettingDto settingDto = SettingDto.toSettingDto(settings, host);
        String appid = settingDto.getAppid();
        String appsecret = settingDto.getAppsecret();
        if (appid == null || appid.isBlank() || appsecret == null || appsecret.isBlank()) {
            return result;
        }

        String url = jscode2sessionUrl
                + "?appid=" + encode(appid)
                + "&secret=" + encode(appsecret)
                + "&js_code=" + encode(code)
                + "&grant_type=authorization_code";
        String resultString = HttpClientUtils.doPostJson(url, "");
        if (resultString == null || resultString.isBlank()) {
            return result;
        }

        WxSession wxSession;
        try {
            wxSession = GSON.fromJson(resultString, WxSession.class);
        } catch (Exception e) {
            return result;
        }
        if (wxSession == null || wxSession.getOpenid() == null || wxSession.getOpenid().isBlank()) {
            // 无效 code、AppSecret 错误或微信接口异常时均返回未登录，不向客户端泄露微信原始响应。
            return result;
        }

        User user = baseMapper.findByOpenid(wxSession.getOpenid());
        if (user == null) {
            user = new User();
            user.setOpenid(wxSession.getOpenid());
            baseMapper.insert(user);
        }

        HttpSession session = request.getSession();
        session.setAttribute("user", user);
        result.setIsLogin(true);
        return result;
    }

    private String encode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8);
    }
}
