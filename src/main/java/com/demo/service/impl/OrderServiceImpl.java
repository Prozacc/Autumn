package com.demo.service.impl;

import com.demo.service.OrderService;
import com.demo.service.UserService;

public class OrderServiceImpl implements OrderService {

    private UserService userService;


    @Override
    public String order() {
        return "点单成功";
    }

    public String getUser() {
        return userService.getUser();
    }
}
