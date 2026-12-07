package org.autumnframework.context.annotation;

import org.autumnframework.beans.factory.BeanCreationException;
import org.autumnframework.beans.factory.annotation.ClassPathScanner;
import org.autumnframework.beans.factory.config.BeanDefinition;
import org.autumnframework.stereotype.Component;

import java.beans.Introspector;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.net.URISyntaxException;
import java.util.Map;
import java.util.Set;

public class ClassPathBeanDefinitionScanner {

    private final Map<String, BeanDefinition> registry;

    public ClassPathBeanDefinitionScanner(Map<String, BeanDefinition> registry) {
        this.registry = registry;
    }

    public void doScan(String basePackage, String scope) throws IOException, URISyntaxException {
        Set<Class<?>> classes = ClassPathScanner.scan(basePackage);
        for (Class<?> aClass : classes) {
            // 把类名首字母变成小写，生成默认beanName
            String beanName = Introspector.decapitalize(aClass.getSimpleName());
            // 判断类上有无注解
            if (!aClass.isAnnotationPresent(Component.class)) {
                continue;
            }
            // 判断是不是接口，和抽象类。接口不能实例化
            if (aClass.isInterface() || Modifier.isAbstract(aClass.getModifiers())) {
                continue;// 跳过接口和抽象类
            }
            // 如果已经实例化了，跳过
            if (registry.containsKey(beanName)) {
                throw new BeanCreationException("beanName冲突", beanName);
            }
            BeanDefinition beanDefinition = new BeanDefinition();
            beanDefinition.setBeanClass(aClass);
            beanDefinition.setScope(scope);
            registry.put(beanName, beanDefinition);
        }
    }
}
