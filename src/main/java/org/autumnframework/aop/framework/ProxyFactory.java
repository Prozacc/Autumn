package org.autumnframework.aop.framework;

import org.autumnframework.aop.MethodInterceptor;

import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

/**
 * 对外接口，给 target + 拦截器，产出代理
 * 代理工厂，
 */
public class ProxyFactory {

    private Object target;

    private List<MethodInterceptor> interceptors = new ArrayList<>();

    public ProxyFactory(){}

    public ProxyFactory(Object target, MethodInterceptor interceptor) {
        this.target = target;
        this.interceptors.add(interceptor);
    }
    /**
     * 生成代理对象
     * @return
     */
    public Object getProxy() {
        // 把 target 和 interceptors 塞给执行器
        JdkDynamicAopProxy handler = new JdkDynamicAopProxy(target, interceptors);

        // 调用 JDK 的 API 生成代理对象，把 handler 传进去
        return Proxy.newProxyInstance(
                target.getClass().getClassLoader(),
                target.getClass().getInterfaces(),
                handler // 传进去之后，JVM 拦截到方法调用时，就会调 handler 的 invoke
        );
    }

    public void setTarget(Object target) {
        this.target = target;
    }

    public void addInterceptor(MethodInterceptor interceptor){
        this.interceptors.add(interceptor);
    }
}
