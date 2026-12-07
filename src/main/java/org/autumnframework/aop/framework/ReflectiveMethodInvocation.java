package org.autumnframework.aop.framework;

import org.autumnframework.aop.MethodInterceptor;

import java.lang.reflect.Method;
import java.util.List;

public class ReflectiveMethodInvocation implements MethodInvocation{

    private final Object target;

    private final Method method;

    private final Object[] args;

    private final List<MethodInterceptor> interceptors;

    private Integer currentInterceptorIndex = -1;

    public ReflectiveMethodInvocation(Object target, Method method, Object[] args, List<MethodInterceptor> interceptors) {
        this.target = target;
        this.method = method;
        this.args = args;
        this.interceptors = interceptors;
    }

    @Override
    public Method getMethod() {
        return this.method;
    }

    @Override
    public Object[] getArguments() {
        return this.args;
    }

    @Override
    public Object getThis() {
        return this.target;
    }

    @Override
    public Object proceed() throws Throwable {
        // 发现拦截器，执行前置逻辑； 拦截器调用 invocation.proceed
        // proceed 进入拦截器2，执行前置逻辑，拦截器2调用 invocation.proceed
        // proceed 发现没有拦截器了，反射执行目标方法

        // 如果当前索引已经到列表的最后一个了，说明拦截器跑完了，该执行目标方法了
        if (this.currentInterceptorIndex == this.interceptors.size() -1) {
            return method.invoke(target, args);
        }

        // 后面还有拦截器，游标往后移动一位，把下一个拦截器拿出来
        this.currentInterceptorIndex ++;
        MethodInterceptor interceptor = this.interceptors.get(currentInterceptorIndex);

        // 执行拦截器的 invoke 方法，并把自己(this)传进去
        // 等待拦截器内部调用 this.proceed()
        return interceptor.invoke(this);
    }
}
