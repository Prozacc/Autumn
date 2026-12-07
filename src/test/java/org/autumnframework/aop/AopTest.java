package org.autumnframework.aop;

import org.autumnframework.context.ApplicationContext;
import org.autumnframework.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;

public class AopTest {

    private static final String BASE_PACKAGE = "org.autumnframework";

    @Test
    void beanFromContainerIsProxy() throws IOException, URISyntaxException, ReflectiveOperationException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");

        UserService bean = ctx.getBean(UserService.class);

        Assertions.assertTrue(bean.getClass().getName().contains("$Proxy"),
                "带 @Inspect 的 bean 从容器取出应是 JDK 代理，实际：" + bean.getClass().getName());
        Assertions.assertNotNull(bean.getUser(), "通过代理调用方法应正常返回");
    }

    @Test
    void proxyIsReusedFromCache() throws IOException, URISyntaxException, ReflectiveOperationException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");

        Object a = ctx.getBean("userServiceImpl");
        Object b = ctx.getBean("userServiceImpl");

        Assertions.assertSame(a, b, "两次取同一 beanName 应拿到同一个代理实例");
        Assertions.assertTrue(a.getClass().getName().contains("$Proxy"));
    }
}
