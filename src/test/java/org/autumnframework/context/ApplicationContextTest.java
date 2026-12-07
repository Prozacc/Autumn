package org.autumnframework.context;

import org.autumnframework.service.IdService;
import org.autumnframework.service.UserService;
import org.autumnframework.service.Impl.UserServiceImpl;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;

public class ApplicationContextTest {

    private static final String BASE_PACKAGE = "org.autumnframework";

    @Test
    void getBeanTest() throws IOException, URISyntaxException,
            IllegalAccessException, NoSuchFieldException, InvocationTargetException,
            NoSuchMethodException, InstantiationException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        UserService bean = ctx.getBean(UserService.class);
        Assertions.assertNotNull(bean, "按接口类型应能取到 bean");
        Assertions.assertNotNull(bean.getUser(), "三层调用应返回结果");
    }

    @Test
    void prototypeTest() throws IOException, URISyntaxException, NoSuchFieldException,
            InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "prototype");
        Object a = ctx.getBean("userServiceImpl");
        Object b = ctx.getBean("userServiceImpl");
        Assertions.assertNotSame(a, b, "prototype 每次应返回新实例");
        Assertions.assertFalse(ctx.singletonObject.containsKey("userServiceImpl"),
                "prototype 不应进入一级缓存");
    }

    @Test
    void getBeanByIdService() throws IOException, URISyntaxException,
            NoSuchFieldException, InvocationTargetException, NoSuchMethodException,
            InstantiationException, IllegalAccessException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        IdService bean = ctx.getBean(IdService.class);
        Assertions.assertNotNull(bean);
        Assertions.assertEquals("1", bean.next());
    }
}
