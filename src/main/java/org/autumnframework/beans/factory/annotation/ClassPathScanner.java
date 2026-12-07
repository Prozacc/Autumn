package org.autumnframework.beans.factory.annotation;

import org.autumnframework.context.ApplicationContextException;

import java.io.File;
import java.io.IOException;
import java.net.URISyntaxException;
import java.net.URL;
import java.nio.file.AccessDeniedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.*;
import java.util.stream.Stream;

public class ClassPathScanner {

    public static Set<Class<?>> scan(String basePackage) throws IOException, URISyntaxException {
        // 将 com.demo 替换成 com/demo
        String path = basePackage.replace(".", "/");

        // 拿到类加载器
        ClassLoader cl = Thread.currentThread().getContextClassLoader();
        Set<Class<?>> classes = new LinkedHashSet<>();
        try {
            Enumeration<URL> urls = cl.getResources(path);

            while (urls.hasMoreElements()) {
                URL url = urls.nextElement();

                if (!"file".equals(url.getProtocol())) {
                    throw new UnsupportedOperationException("暂不支持扫描 " + url.getProtocol() + " 协议：" + url);
                }
                // url.toURI 如果有空格、中文、？、#等非法字符做百分号编码
                // Path 校验 URI， 校验 URI 是file Schema、是绝对路径、没有 query/fragment，然后转成本地 Path
                Path dir = Paths.get(url.toURI());

                // walk 遍历所有的子目录
                try (Stream<Path> walk = Files.walk(dir)) {
                    // 将子目录最后加上.class
                    List<Path> files = walk.filter(p -> p.toString().endsWith(".class")).toList();

                    for (Path file : files) {
                        String replace = dir.relativize(file).toString().replace(File.separatorChar, '/');
                        String fqcn = basePackage + "." + replace.substring(0, replace.length() - ".class".length()).replace('/', '.');
                        if (fqcn.contains("$")) {
                            continue;
                        }
                        // 类加载器真正加载
                        classes.add(Class.forName(fqcn, false, cl));
                    }
                }
            }
        } catch (Exception e) {
            throw new ApplicationContextException("扫描失败", e);
        }
        if (classes.isEmpty()) {
            throw new ApplicationContextException("没扫描到类");
        }
        return classes;
    }
}
