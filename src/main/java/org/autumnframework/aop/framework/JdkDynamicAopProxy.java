package org.autumnframework.aop.framework;

import org.autumnframework.aop.MethodInterceptor;

import java.lang.reflect.InvocationHandler;
import java.lang.reflect.Method;
import java.util.List;

/**
 * InvocationHandler 实现，链推进
 * 当调用代理对象的任何方法时，都会进入 invoke 方法，在这个方法中会组装, MethodInvocation对象，启动拦截链
 */
public class JdkDynamicAopProxy implements InvocationHandler {

    private Object target;

    private List<MethodInterceptor> interceptors;

    public JdkDynamicAopProxy(Object target, List<MethodInterceptor> interceptors) {
        this.target = target;
        this.interceptors = interceptors;
    }

    /**
     * 触发者是 JVM
     * @param proxy the proxy instance that the method was invoked on
     *
     * @param method the {@code Method} instance corresponding to
     * the interface method invoked on the proxy instance.  The declaring
     * class of the {@code Method} object will be the interface that
     * the method was declared in, which may be a superinterface of the
     * proxy interface that the proxy class inherits the method through.
     *
     * @param args an array of objects containing the values of the
     * arguments passed in the method invocation on the proxy instance,
     * or {@code null} if interface method takes no arguments.
     * Arguments of primitive types are wrapped in instances of the
     * appropriate primitive wrapper class, such as
     * {@code java.lang.Integer} or {@code java.lang.Boolean}.
     *
     * @return
     * @throws Throwable
     */
    @Override
    public Object invoke(Object proxy, Method method, Object[] args) throws Throwable {
        // 打包代理执行器
        MethodInvocation invocation = new ReflectiveMethodInvocation(this.target, method, args, this.interceptors);

        // 启动责任链
        return invocation.proceed();
    }
}
