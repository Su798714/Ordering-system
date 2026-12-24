package com.example.order.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.order.bean.Result;
import com.example.order.entity.User;
import jakarta.servlet.http.HttpServletRequest;

public interface IUserService extends IService<User> {
    Result login(String code, HttpServletRequest request);
}