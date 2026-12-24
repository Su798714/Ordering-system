package com.example.order.controller;

import com.example.order.bean.Param;
import com.example.order.bean.Result;
import com.example.order.service.IUserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;

@RestController
@RequestMapping("/user")
public class UserController {

    @Autowired
    IUserService userService;

    /**
     * 检查登录状态
     */
    @GetMapping("/checkLogin")
    public Result checkLogin(HttpServletRequest request){
        Result result=new Result();
        HttpSession session=request.getSession();

        //如果已登录，则session中存放有user
        if(session.getAttribute("user")==null)
            result.setIsLogin(false);//表示未登录状态
        else
            //表示曾经登录成功过，目前处于登录成功状态
            result.setIsLogin(true);

        return result;
    }

    /**
     * 微信登录
     */
    @GetMapping("/login")
    public Result login(Param param, HttpServletRequest request) {
        Result result = new Result();
        try {
            result = userService.login(param.getJs_code(), request);
        } catch (Exception e) {
            result.setIsLogin(false);
            e.printStackTrace();
        }
        return result;
    }
}