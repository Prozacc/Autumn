package org.autumnframework.service.Impl;

import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.dto.User;
import org.autumnframework.service.OrderService;
import org.autumnframework.service.UserService;
import org.autumnframework.stereotype.Component;
import org.autumnframework.stereotype.Inspect;

@Inspect
@Component
public class UserServiceImpl implements UserService {

    @Autowired
    public OrderService orderService;

    @Override
    public User getUser() {
        return new User(orderService.order(), "age", "sex");
    }

    @Override
    public void insertUser() {
        User user = new User();
        user.setUsername("username");
        user.setAge("age");
    }
}
