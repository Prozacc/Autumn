package org.autumnframework.context;

import org.autumnframework.beans.factory.BeanCreationException;
import org.autumnframework.beans.factory.NoSuchBeanDefinitionException;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.util.Set;

public class FailureInjectionTest {

    private static final String BASE_PACKAGE = "org.autumnframework";

    @Test
    void UnregisteredBeanName() throws IOException, URISyntaxException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        NoSuchBeanDefinitionException e = Assertions.assertThrows(
                NoSuchBeanDefinitionException.class, () -> ctx.getBean("nope"));
        Assertions.assertTrue(e.getMessage().contains("nope"),
                "报错应包含找不到的 beanName：" + e.getMessage());
    }

    @Test
    void UnregisterBeanType() throws IOException, URISyntaxException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        NoSuchBeanDefinitionException e = Assertions.assertThrows(
                NoSuchBeanDefinitionException.class, () -> ctx.getBean(Runnable.class));
        Assertions.assertTrue(e.getMessage().contains(Runnable.class.getName()),
                "报错应包含找不到的类型：" + e.getMessage());
    }

    @Test
    void prototypeTest() throws IOException, URISyntaxException, NoSuchFieldException,
            InvocationTargetException, NoSuchMethodException, InstantiationException, IllegalAccessException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "prototype");
        Object a = ctx.getBean("idServiceImpl");
        Object b = ctx.getBean("idServiceImpl");
        Assertions.assertNotSame(a, b, "prototype 每次应返回新实例");
        Assertions.assertFalse(ctx.singletonObject.containsKey("idServiceImpl"),
                "prototype 不应进入一级缓存");
    }

    @Test
    void ConstructorThrowsException() throws IOException, URISyntaxException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        BeanCreationException e = Assertions.assertThrows(
                BeanCreationException.class, () -> ctx.getBean("brokenService"));
        Assertions.assertNotNull(e.getCause(), "必须保留原始异常");
        Assertions.assertTrue(e.getMessage().contains("brokenService"),
                "报错应包含 beanName：" + e.getMessage());
    }

    @Test
    void SingletonCreatedRepeatedly() throws IOException, URISyntaxException,
            NoSuchFieldException, InvocationTargetException, IllegalAccessException,
            NoSuchMethodException, InstantiationException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        Object a = ctx.getBean("userServiceImpl");
        Object b = ctx.getBean("userServiceImpl");
        Assertions.assertSame(a, b, "singleton 多次获取应是同一实例");
        Assertions.assertTrue(ctx.singletonObject.containsKey("userServiceImpl"),
                "singleton 应进入一级缓存");
    }

    @Test
    void OnlyComponentClassesRegistered() throws IOException, URISyntaxException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");
        Set<String> keys = ctx.registry.keySet();
        Assertions.assertTrue(keys.contains("userServiceImpl"));
        Assertions.assertTrue(keys.contains("idServiceImpl"));
        Assertions.assertTrue(keys.contains("brokenService"));
        Assertions.assertFalse(keys.contains("user"), "DTO 没有 @Component，不应注册");
        Assertions.assertFalse(keys.contains("userService"), "接口不应注册");
    }
}
