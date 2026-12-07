package org.autumnframework.aop.framework;

import java.lang.reflect.Method;

/**
 * 拦截链上下文，持有 target/method/args
 * 方法调用，连接点 Joinpoint, 里面包装了目标对象、目标方法、方法参数，以及所有拦截器列表
 * 表示正在执行的方法，它必须提供获取目标对象、目标方法、参数的能力。
 */
public interface MethodInvocation {

    Method getMethod();

    Object[] getArguments();

    Object getThis();

    Object proceed() throws Throwable;
}
