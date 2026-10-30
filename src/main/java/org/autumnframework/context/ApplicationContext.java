package org.autumnframework.context;

import org.autumnframework.beans.factory.annotation.Autowired;
import org.autumnframework.beans.factory.config.BeanDefinition;
import org.autumnframework.context.annotation.ClassPathBeanDefinitionScanner;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.net.URISyntaxException;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class ApplicationContext {
    /**
     * beanName, beanDefinition
     */
    public final Map<String, Object> singletonObject = new HashMap<>();
    public final Map<String, Object> earlySingletonObjects = new HashMap<>();
    public final Map<String, BeanDefinition> registry = new LinkedHashMap<>();

    public ApplicationContext(String basePackage) throws IOException, URISyntaxException {
        new ClassPathBeanDefinitionScanner(registry).doScan(basePackage);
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
        // 1. 查找一级缓存
        Object bean = singletonObject.get(beanName);
        if (bean != null) {
            return  bean;
        }
        // 2. 查找二级缓存
        bean = earlySingletonObjects.get(beanName);
        if (bean != null) {
            return bean;
        }

        // 3. 通过 beanName 去容器里直接去 Class 类型
        BeanDefinition beanDefinition = registry.get(beanName);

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
            throw new IllegalStateException("没有" + type.getName() + "类型的 bean，已注册：" + registry.keySet());
        }

        if (candidates.size() > 1) {
            throw new IllegalStateException("类型" + type.getName() + "有多个候选值" + candidates);
        }

//        System.out.println(candidates);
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
        Object bean = bd.getBeanClass().getDeclaredConstructor().newInstance();
        System.out.println("bean:" + bean);
        System.out.println("bean.DeclaredFields: " + bean.getClass().getDeclaredFields());
        // 2. 放进二级缓存
        earlySingletonObjects.put(beanName, bean);
        // 2. 给实例化对象依次赋值
        for (Field field : bean.getClass().getDeclaredFields()) {
            System.out.println("field:" + field);
            if (!field.isAnnotationPresent(Autowired.class)) {
                continue;
            }
            Object dep = getBean(field.getType());
            System.out.println(field.getType());
            System.out.println("dep:" + dep);
            field.set(bean, dep);
        }

        // 清除二级缓存
        earlySingletonObjects.remove(beanName);
        // 转正
        singletonObject.put(beanName, bean);
        return bean;
    }
}
