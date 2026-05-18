# 脚本开发指南

## 如何编写支持中断的脚本

为了确保脚本能够在用户点击停止按钮时正确停止执行，请按照以下步骤编写脚本：

### 1. 继承AbstractScript类

所有脚本都应该继承自`AbstractScript`类，这样可以获得中断功能的支持。

```java
@ScriptComponent
public class MyScript extends AbstractScript {
    // 脚本实现
}
```

### 2. 实现doExecute方法

不再需要手动设置运行状态，AbstractScript会自动处理。只需要实现doExecute方法：

```java
@Override
protected Map<String, Object> doExecute(Map<String, Object> parameters) {
    // 脚本逻辑
    // ...
    return result;
}
```

### 3. 在关键执行点检查中断状态

在脚本执行的关键节点，特别是在循环或长时间操作前，调用`checkInterrupt()`方法：

```java
// 在循环开始前检查
for (int i = 0; i < 100; i++) {
    checkInterrupt();
    // 循环逻辑
}

// 在长时间操作前检查
checkInterrupt();
// 执行长时间操作
```

### 4. 使用safeDelay代替Thread.sleep

当需要延迟时，使用`safeDelay()`方法代替`Thread.sleep()`，这样在延迟过程中也能响应中断：

```java
// 不推荐：Thread.sleep(1000);
// 推荐：
safeDelay(1000);
```

### 5. 完整示例

```java
@ScriptComponent
public class MyScript extends AbstractScript {

    @Override
    public String getName() {
        return "myscript";
    }

    @Override
    public String getDescription() {
        return "我的脚本";
    }

    @Override
    protected Map<String, Object> doExecute(Map<String, Object> parameters) {
        Map<String, Object> result = new HashMap<>();
        
        // 模拟长时间执行
        for (int i = 0; i < 10; i++) {
            checkInterrupt(); // 检查中断
            safeDelay(1000); // 安全延迟
            logger.info("执行步骤: {}/10", i+1);
        }
        
        checkInterrupt(); // 最后检查
        result.put("status", "完成");
        return result;
    }
}
```

## 中断机制工作原理

1. 当用户点击停止按钮时，`ScriptExecutionService.stopScript()`被调用
2. 脚本的`interrupt()`方法被调用，设置`interrupted`标志为true
3. 脚本在执行过程中调用`checkInterrupt()`时，会检测到`interrupted`标志
4. 如果检测到中断，会抛出`RuntimeException`，终止脚本执行
5. 异常会被捕获并显示给用户，脚本执行结束

## 注意事项

- 所有脚本都应该继承自`AbstractScript`以获得中断功能
- 对于长时间运行的脚本，应在适当的地方添加`checkInterrupt()`调用
- 对于需要延迟的操作，应使用`safeDelay()`方法
- 确保在脚本执行的关键节点都有中断检查，以确保脚本能够及时响应停止请求
