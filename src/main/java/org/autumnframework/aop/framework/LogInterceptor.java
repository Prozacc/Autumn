package org.autumnframework.aop.framework;

import org.autumnframework.aop.MethodInterceptor;

public class LogInterceptor implements MethodInterceptor {

    @Override
    public Object invoke(MethodInvocation invocation) throws Throwable {
        System.out.println("方法调用" + invocation.getMethod().toString());
        return invocation.proceed();
    }
}
