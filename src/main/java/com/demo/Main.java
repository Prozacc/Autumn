package com.demo;

import com.demo.service.impl.UserServiceImpl;
import org.autumnframework.context.ApplicationContext;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;

public class Main {
    public static void main(String[] args) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException, IOException, URISyntaxException {

        ApplicationContext applicationContext = new ApplicationContext("com.demo");

        UserServiceImpl userService = (UserServiceImpl) applicationContext.getBean("userServiceImpl");
        System.out.println(userService.getUser());
    }
}