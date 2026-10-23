package com.demo.service.impl;

import com.demo.service.OrderService;
import com.demo.service.UserService;

public class UserServiceImpl implements UserService {

    private OrderService order;

    public UserServiceImpl(){}

    public String order() {
        return order.order();
    }
    @Override
    public String setUser() {
        return "setUser";
    }

    @Override
    public String getUser() {
        return "getUser";
    }
}
