package org.autumnframework.stereotype;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

@Target(ElementType.TYPE)                   // 限定只能标注在类型上
@Retention(RetentionPolicy.RUNTIME)         // 保留到运行时
public @interface Component {               // @interface 定义注解类型，这是语法不是元注解
}
