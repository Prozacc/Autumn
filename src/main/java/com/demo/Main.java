package com.demo;

import com.demo.service.UserService;
import org.autumnframework.beans.factory.config.BeanDefinition;
import org.autumnframework.beans.factory.config.PropertyValue;
import org.autumnframework.context.ApplicationContext;

import java.lang.reflect.InvocationTargetException;

public class Main {
    public static void main(String[] args) throws ClassNotFoundException, NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException {

        ApplicationContext applicationContext = new ApplicationContext();
        BeanDefinition userBeanDefinition = new BeanDefinition();
        Class<?> userServiceImplClass = Class.forName("com.demo.service.impl.UserServiceImpl");
        userBeanDefinition.setBeanClass(userServiceImplClass);

        BeanDefinition orderBeanDefinition = new BeanDefinition();
        Class<?> orderServiceImplClass = Class.forName("com.demo.service.impl.OrderServiceImpl");
        orderBeanDefinition.setBeanClass(orderServiceImplClass);

        userBeanDefinition.addPropertyValue(new PropertyValue("order", "OrderService", true));
        orderBeanDefinition.addPropertyValue(new PropertyValue("userService", "UserService", true));

        applicationContext.register("userService", userBeanDefinition);
        applicationContext.register("order", orderBeanDefinition);


        UserService userService = (UserService) applicationContext.getBean("userService");

        System.out.println(userService.order());
    }
}