package org.autumnframework.beans.factory.annotation;

import org.autumnframework.context.ApplicationContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Set;

public class ClassPathScannerTest {

    private static final String BASE_PACKAGE = "org.autumnframework";

    @Test
    @DisplayName("扫包")
    void scanPackage() throws IOException, URISyntaxException {
        Set<Class<?>> classes = ClassPathScanner.scan(BASE_PACKAGE);
        Assertions.assertFalse(classes.isEmpty(), "扫描结果为空");
        Assertions.assertTrue(classes.stream().anyMatch(c -> c.getSimpleName().equals("UserServiceImpl")),
                "应扫到 UserServiceImpl");
        Assertions.assertTrue(classes.stream().noneMatch(c -> c.getName().contains("$")),
                "内部类没被过滤");
    }

    @Test
    @DisplayName("测试统一注册")
    void doScanTest() throws IOException, URISyntaxException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "prototype");
        Assertions.assertTrue(ctx.registry.containsKey("userServiceImpl"));
        Assertions.assertTrue(ctx.registry.containsKey("idServiceImpl"));
        Assertions.assertFalse(ctx.registry.containsKey("user"), "DTO 不应注册");
    }
}
