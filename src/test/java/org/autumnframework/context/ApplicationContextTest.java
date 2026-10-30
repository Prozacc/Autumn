package org.autumnframework.context;

import com.demo.service.impl.UserServiceImpl;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;

public class ApplicationContextTest {

    @Test
    void getBeanTest() throws IOException, URISyntaxException, IllegalAccessException, NoSuchFieldException, InvocationTargetException, NoSuchMethodException, InstantiationException {
        ApplicationContext applicationContext = new ApplicationContext("com.demo");
        UserServiceImpl userService = applicationContext.getBean(UserServiceImpl.class);
        Field declaredField = UserServiceImpl.class.getDeclaredField("order");
        declaredField.setAccessible(true);
        System.out.println(declaredField.get(userService));
        System.out.println(userService.order());

    }
}
