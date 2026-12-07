package org.autumnframework.aop;

import org.autumnframework.aop.framework.MethodInvocation;

/**
 * 拦截器接口，实现这个接口来编写具体的增强逻辑
 * 如果我是开发者， 我想在目标方法开始前打印日志，需要从该方法中拿到什么信息（至少我得控制目标方法继续往下执行）
 */
public interface MethodInterceptor {

    Object invoke(MethodInvocation invocation) throws Throwable;
}
