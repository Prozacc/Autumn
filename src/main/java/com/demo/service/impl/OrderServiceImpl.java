package com.demo.service.impl;

import com.demo.service.OrderService;
import com.demo.service.UserService;
import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.stereotype.Component;

@Component
public class OrderServiceImpl implements OrderService {

    @Autowired
    public UserService userService;


    @Override
    public String order() {
        return "点单成功";
    }

    public String getUser() {
        return userService.getUser();
    }
}
