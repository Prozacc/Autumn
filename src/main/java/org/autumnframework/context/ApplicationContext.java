package org.autumnframework.context;

import org.autumnframework.aop.framework.LogInterceptor;
import org.autumnframework.aop.framework.ProxyFactory;
import org.autumnframework.beans.factory.BeanCreationException;
import org.autumnframework.beans.factory.BeanCurrentlyInCreationException;
import org.autumnframework.beans.factory.NoSuchBeanDefinitionException;
import org.autumnframework.beans.factory.NoUniqueBeanDefinitionException;
import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.beans.factory.config.BeanDefinition;
import org.autumnframework.context.annotation.ClassPathBeanDefinitionScanner;
import org.autumnframework.stereotype.Inspect;

import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.util.*;

public class ApplicationContext {
    /**
     * beanName, beanDefinition
     */
    public final Map<String, Object> singletonObject = new HashMap<>();
    public final Map<String, Object> earlySingletonObjects = new HashMap<>();
    public final Map<String, BeanDefinition> registry = new LinkedHashMap<>();
    public final Set<String> prototypesCurrentlyInCreation = new HashSet<>();

    public ApplicationContext(String basePackage, String scope) throws IOException, URISyntaxException {
        new ClassPathBeanDefinitionScanner(registry).doScan(basePackage, scope);
    }

    public ApplicationContext() throws IOException, URISyntaxException {
        new ClassPathBeanDefinitionScanner(registry).doScan("org.autumnframework", "singleton");
    }

    /**
     * 登记对象，
     * @param beanName
     * @param beanDefinition
     */
    public void register(String beanName, BeanDefinition beanDefinition) throws ClassNotFoundException {
        // 1. 传进classname 拿到 class类型，然后存进beanDefinition
        registry.put(beanName, beanDefinition);
    }

    /**
     * 根据beanName,实例化并赋值返回bean
     * @param beanName
     * @return
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws InstantiationException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    public Object getBean(String beanName) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException {

        // 3. 通过 beanName 去容器里直接去 Class 类型
        BeanDefinition beanDefinition = registry.get(beanName);
        if (beanDefinition == null) {
            throw new NoSuchBeanDefinitionException("未找到bean: ", beanName);
        }
        String scope = beanDefinition.getScope();
        if ("prototype".equals(scope)){
            if (!prototypesCurrentlyInCreation.add(beanName)) {
                throw new BeanCurrentlyInCreationException("prototype bean [" + beanName + "] 出现循环依赖，链路：" + prototypesCurrentlyInCreation);
            }
            try {
                return doCreateBean(beanName, beanDefinition);
            } finally {
                prototypesCurrentlyInCreation.remove(beanName);
            }
        }

        // 1. 查找一级缓存
        Object bean = singletonObject.get(beanName);
        if (bean != null) {
            return bean;
        }
        // 2. 查找二级缓存
        bean = earlySingletonObjects.get(beanName);
        if (bean != null) {
            return bean;
        }

        // 4. 实例化，创建对象
        bean  = doCreateBean(beanName, beanDefinition);

        // 6. 返回对象
        return bean;
    }

    public <T> T getBean(Class<T> type) throws IllegalAccessException, NoSuchFieldException, InvocationTargetException, NoSuchMethodException, InstantiationException {
        List<String> candidates = registry.entrySet().stream()
                .filter(e -> type.isAssignableFrom(e.getValue().getBeanClass()))
                .map(Map.Entry::getKey)
                .toList();
        if (candidates.isEmpty()) {
            throw new NoSuchBeanDefinitionException("没有该类型的bean", type.getName());
        }

        if (candidates.size() > 1) {
            throw new NoUniqueBeanDefinitionException("该bean有多个候选值", type.getName());
        }

        return (T) getBean(candidates.get(0));  // 转调按名字取
    }

    /**
     * 实例化， 赋值，放入容器
     * @param bd
     * @return
     * @throws NoSuchMethodException
     * @throws InvocationTargetException
     * @throws InstantiationException
     * @throws IllegalAccessException
     * @throws NoSuchFieldException
     */
    public Object doCreateBean(String beanName, BeanDefinition bd) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException {
        // 1. 通过反射实例化对象
        Object bean;
        try {
            bean = bd.getBeanClass().getDeclaredConstructor().newInstance();
        } catch (ReflectiveOperationException e) {
            throw new BeanCreationException("创建 bean [" + beanName + "]失败: " + e.getMessage(), e);
        }

        // 是否需要被代理，检查是否有注解，如果有注解，就注册代理对象
        Object proxy = bean;
        if (bean.getClass().isAnnotationPresent(Inspect.class)) {
            ProxyFactory proxyFactory = new ProxyFactory(bean, new LogInterceptor());
            proxy = proxyFactory.getProxy();
        }

        BeanDefinition beanDefinition = registry.get(beanName);
        if (beanDefinition == null) {
            throw new NoSuchBeanDefinitionException("未找到bean: ", beanName);
        }

        Boolean singleton = "singleton".equals(beanDefinition.getScope());

        // 2. 放进二级缓存
        if (singleton) {
            earlySingletonObjects.put(beanName, proxy);
        }

        // 2. 给实例化对象依次赋值
        for (Field field : bean.getClass().getDeclaredFields()) {
            if (!field.isAnnotationPresent(Autowired.class)) {
                continue;
            }
            Object dep = getBean(field.getType());
            field.set(bean, dep);
        }

        if (singleton) {
            // 清除二级缓存
            earlySingletonObjects.remove(beanName);
            // 转正
            singletonObject.put(beanName, proxy);
        }
        return proxy;
    }
}
