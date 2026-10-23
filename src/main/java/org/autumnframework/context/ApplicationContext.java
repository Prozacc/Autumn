package org.autumnframework.context;

import org.autumnframework.beans.factory.config.BeanDefinition;
import org.autumnframework.beans.factory.config.PropertyValue;

import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.Map;

public class ApplicationContext {
    /**
     * beanName, beanDefinition
     */
    public final Map<String, Object> singletonObject = new HashMap<>();
    public final Map<String, BeanDefinition> registry = new HashMap<>();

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
        // 1.
        Object bean = singletonObject.get(beanName);
        if (bean != null) {
            return bean;
        }
        // 2. 通过 beanName 去容器里直接去 Class 类型
        BeanDefinition beanDefinition = registry.get(beanName);

        // 4. 实例化，创建对象
        bean  = doCreateBean(beanDefinition);

        // 5. 把对象存进容器
        singletonObject.put(beanName, bean);
        // 6. 返回对象
        return bean;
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
    public Object doCreateBean(BeanDefinition bd) throws NoSuchMethodException, InvocationTargetException, InstantiationException, IllegalAccessException, NoSuchFieldException {
        // 1. 拿到 BeanClass 实例化
        Object bean = bd.getBeanClass().getDeclaredConstructor().newInstance();
        // 2. 给实例化对象依次赋值
        for (PropertyValue pv : bd.getPropertyValues()) {
            // 反射拿到成员对象
            Field declaredField = bean.getClass().getDeclaredField(pv.getName());

            declaredField.setAccessible(true);

            Object value = pv.getValue();
            // 如果 ref 是 true，说明是类成员对象
            if (pv.getRef()) {
                value = getBean(pv.getName());
            }
            // 赋值
            declaredField.set(bean, value);
        }
        return bean;
    }
}
