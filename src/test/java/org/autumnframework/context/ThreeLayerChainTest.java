package org.autumnframework.context;

import org.autumnframework.dto.User;
import org.autumnframework.service.UserService;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.PrintStream;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;

public class ThreeLayerChainTest {

    private static final String BASE_PACKAGE = "org.autumnframework";

    @Test
    void autowiredChainReachesBottom() throws IOException, URISyntaxException,
            NoSuchFieldException, InvocationTargetException, NoSuchMethodException,
            InstantiationException, IllegalAccessException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");

        UserService userService = ctx.getBean(UserService.class);
        User user = userService.getUser();

        Assertions.assertNotNull(user, "三层调用链应返回结果");
        Assertions.assertEquals("order-1", user.getUsername(),
                "值应穿过 UserService → OrderService → IdService 三层");
    }

    @Test
    void everyLayerInChainIsProxied() throws IOException, URISyntaxException,
            NoSuchFieldException, InvocationTargetException, NoSuchMethodException,
            InstantiationException, IllegalAccessException {
        ApplicationContext ctx = new ApplicationContext(BASE_PACKAGE, "singleton");

        PrintStream original = System.out;
        ByteArrayOutputStream buffer = new ByteArrayOutputStream();
        System.setOut(new PrintStream(buffer));
        try {
            ctx.getBean(UserService.class).getUser();
        } finally {
            System.setOut(original);
        }

        String log = buffer.toString();
        Assertions.assertEquals(3, countOccurrences(log, "方法调用"),
                "三层都带 @Inspect，应各触发一次拦截，实际日志：\n" + log);
    }

    private static int countOccurrences(String text, String token) {
        int count = 0;
        int from = 0;
        while ((from = text.indexOf(token, from)) >= 0) {
            count++;
            from += token.length();
        }
        return count;
    }
}
