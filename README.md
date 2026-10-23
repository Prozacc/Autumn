# 从哪儿开始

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
3. 在`doCreateBean`中，当实例化且赋值完成后，需要将二级缓存中的`bean`转正到一级缓存中。清空二级缓存，在一级缓存中加入第一个`bean`