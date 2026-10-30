package com.demo.service.impl;

import com.demo.service.OrderService;
import com.demo.service.UserService;
import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.stereotype.Component;

@Component
public class UserServiceImpl implements UserService {

    @Autowired
    public OrderService order;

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
