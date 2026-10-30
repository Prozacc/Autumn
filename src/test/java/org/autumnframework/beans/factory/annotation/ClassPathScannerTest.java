package org.autumnframework.beans.factory.annotation;

import org.autumnframework.context.ApplicationContext;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.io.IOException;
import java.net.URISyntaxException;
import java.util.Set;


public class ClassPathScannerTest {

    @Test
    @DisplayName("扫包")
    void scanPackage() throws IOException, URISyntaxException {
        Set<Class<?>> classes = ClassPathScanner.scan("com.demo");
        System.out.println(classes);
        /**
         * assert 断言，
         * assertTrue 断言为真
         * assertFalse 断言为假
         * assertEquals 断言相等
         *
         */
        Assertions.assertFalse(classes.isEmpty(), "扫描结果为空");
        Assertions.assertTrue(classes.stream().anyMatch(c -> c.getSimpleName().equals("UserServiceImpl")));
        Assertions.assertTrue(classes.stream().noneMatch(c -> c.getName().contains("$")), "内部类没被过滤");
        Assertions.assertEquals(6, classes.size());
    }

    @Test
    @DisplayName("测试统一注册")
    void doScanTest() throws IOException, URISyntaxException {
        ApplicationContext applicationContext = new ApplicationContext("com.demo");
    }
}
