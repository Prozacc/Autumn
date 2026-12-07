# 基于Spring的逻辑开发的最小化spring---Autumn
下面写好了详细的逻辑步骤，跟随步骤阅读代码，学习 Srping，涵盖了Spring的核心逻辑
包含bean的生命周期，循环依赖，AOP，注解式开发等

# 从哪儿开始
`registry:` 该表是定义表
`singletonObject:`一级缓存存实例
``
## 第一步：注册和登记
`getBean` 之前，先要在容器中注册和登记
1. 用 `Class.forName(className)` 拿到 `Class` 对象，存进 `BeanDefinition`。`BeanDefinition` 描述「这个 bean 怎么造」，存 `Class`、`scope`、属性列表，相当于图纸。
2. 一个 bean 对应一条 `BeanDefinition`。
3. `BeanDefinition.propertyValues` 的类型是 `List<PropertyValue>`，每个元素是一次待赋值：
   - `name`：目标字段名；
   - `value`：字面量（`String`、`int` 等）；
   - `ref`：`true` 表示这里要注入另一个 bean。
4. 调用 `register(beanName, beanDefinition)` 把定义写入 `registry`。「注册」和「登记」是同一个动作，`register` 内部就是 `registry.put`，不是两个阶段。
5. 注册完成后，容器里只有图纸，还没有任何对象：

   | 表 | 内容 | 存放物 |
   |---|---|---|
   | `registry` | `beanName → BeanDefinition` | 图纸（`Class` + `scope` + 属性） |
   | `singletonObject` | `beanName → Object` | 实例，`getBean` 之后才有 |

## 第二步：getBean

1. 反射实例化：`bd.getBeanClass().getDeclaredConstructor().newInstance()`。
2. 遍历 `propertyValues` 逐个赋值：`getDeclaredField(name)` 取字段 → `setAccessible(true)` → `field.set(bean, value)`。
3. `ref = true` 时，`value` 换成 `getBean(name)` 的返回值。被注入对象必须同样走完整的 getBean 流程。
4. 全部赋值完成后，把对象放进 `singletonObject`，再返回。
到此处位置无法解决循环依赖：![img.png](img.png)

## 第三步：解决循环依赖
两级缓存解决循环依赖
1. `singletonObject` 是一级缓存，一级缓存存储成品；`earlySingletonObjects`二级缓存，二级缓存存储半成品
2. 在`getBean`中，我们先查找一级缓存有无存储`bean`，如果没有查找二级缓存，如果还没有，那么就需要新建`Bean`
3. 如果`Bean`含有注解`Inspect`说明该类需要增强，代理对象`proxy`会代替被增强对象`target`存入缓存中
3. 在`doCreateBean`中，当实例化且赋值完成后，需要将二级缓存中的`bean`转正到一级缓存中。清空二级缓存，在一级缓存中加入第一个`bean`

## 第四步：扫包
获取包下的 class
1. 将包名`org.autumnframework`转换成路径`org/autumnframework`
2. 取类加载器ClassLoader，使用`Thread.currentThread.getContextClassLoader()`取得当前执行上下文对应的加载器。容器和多应用环境需要按线程/请求切换类加载器
3. ClassLoader 把类路径下的逻辑路径翻译成真实文件的位置
4. 获取路径下所有的子文件，校验 URI，遍历子目录，将所有的路径转换成全限定类名
5. 类加载器真正加载类

## 第五步：统一配置 beanDefinition
1. 先扫包，获取所有的包
2. 判断类头上是否有注解，是否是接口、抽象类。是则跳过。若存在同名 bean，则抛异常
3. 使用 `Introspector.decapitalize(aClass.getSimpleName())` 把类名首字母变成小写，生成默认 beanName
4. 然后创建 `beanDefinition`对象，填入`aClass`
5. 统一注册，把`beanName`和`beanDefinition`放入`registry`。

## 第六步：AOP/路由工厂
1. 给路由工厂 ProxyFactory 传入需要被代理的对象和拦截器，ProxyFactory 根据构造函数接收的两个参数构造
2. ProxyFactory 调用 `getProxy` 创建代理对象

## 第七步：生成代理对象 getProxy
1. 创建 `JdkDynamicAopProxy` 对象，传入需要代理的对象和拦截器（构造方法）
2. 调用 JDK 的 API 生成代理对象，用反射获取被代理对象的类加载器和该对象直接实现或继承的所有接口和 `JdkDynamicAopProxy`对象
3. return 代理对象

## 第八步：代理对象invoke
1. 代理对象调用方法自动触发 `JdkDynamicAopProxy`的`invoke`，`invoke`调用`ReflectiveMethodInvocation`的`process`
2. `ReflectiveMethodInvocation` 需要被代理对象、方法、参数和拦截器列表
3. 发现拦截器，调用拦截器列表的方法
4. 当拦截器执行到最后一个时，说明拦截器跑完了，开始执行目标方法