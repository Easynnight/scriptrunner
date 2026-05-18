# ScriptRunner - 通用脚本运行器

一个基于 Java 8 + Spring Boot + JavaFX 构建的通用脚本运行器，支持可视化界面、自动脚本注册、日志记录等功能。

## 功能特性

- ✅ **可视化界面**：基于 JavaFX 的图形化操作界面
- ✅ **自动脚本注册**：只需实现 `Script` 接口并添加 `@ScriptComponent` 注解，脚本会自动注册到运行器中
- ✅ **脚本管理**：支持启动、停止脚本，显示脚本状态
- ✅ **日志记录**：使用 SLF4J + Logback 记录运行日志
- ✅ **控制台输出**：实时显示脚本执行信息
- ✅ **图片匹配**：集成 OpenCV 实现屏幕图片匹配
- ✅ **键盘鼠标控制**：使用 Robot 类实现自动化操作
- ✅ **打包支持**：支持打包成可执行 JAR 和 EXE 文件

## 快速开始

### 环境要求

- JDK 1.8+
- Maven 3.6+

### 构建项目

```bash
# 编译项目
mvn clean compile

# 打包成 JAR（包含所有依赖）
mvn package -DskipTests

# 运行项目
java -jar target/scriptrunner-1.0-SNAPSHOT.jar
```

### 打包成 EXE

```bash
mvn package -DskipTests
```

打包成功后，在 `target` 目录下会生成 `scriptrunner.exe` 文件。

## 使用方法

### 创建自定义脚本

1. 创建一个新的脚本类，继承 `AbstractScript` 并实现 `doExecute` 方法：

```java
import com.scriptrunner.script.AbstractScript;
import com.scriptrunner.script.ScriptComponent;

import java.util.Map;

@ScriptComponent
public class MyScript extends AbstractScript {
    
    @Override
    protected Map<String, Object> doExecute(Map<String, Object> parameters) {
        // 编写你的脚本逻辑
        // 可以使用 RobotUtils、ScreenImageMatcher 等工具类
        
        // 示例：等待图片出现并点击
        Rectangle rect = ScreenImageMatcher.waitForImageOnScreen("myimage.png", 1000, 30000);
        if (rect != null) {
            RobotUtils.moveMouse(rect.x, rect.y);
            RobotUtils.clickMouseLeft();
        }
        
        return null;
    }
    
    @Override
    public String getName() {
        return "我的自定义脚本";
    }
    
    @Override
    public String getDescription() {
        return "这是一个自定义脚本的描述";
    }
}
```

2. 脚本会在应用启动时自动注册到脚本列表中。

### 工具类使用

#### RobotUtils - 键盘鼠标控制

```java
import com.scriptrunner.tools.RobotUtils;

// 移动鼠标到指定位置
RobotUtils.moveMouse(100, 200);

// 左键单击
RobotUtils.clickMouseLeft();

// 右键单击
RobotUtils.clickMouseRight();

// 键盘输入
RobotUtils.typeString("Hello World");

// 按下并释放按键
RobotUtils.pressAndReleaseKey(KeyEvent.VK_ENTER);

// 延迟等待
RobotUtils.delay(1000); // 1秒
```

#### ScreenImageMatcher - 图片匹配

```java
import com.scriptrunner.tools.ScreenImageMatcher;

// 检查屏幕上是否存在指定图片
boolean exists = ScreenImageMatcher.isImageOnScreen("myimage.png", 0.6);

// 查找图片在屏幕上的位置
Rectangle position = ScreenImageMatcher.findTemplateOnScreen("myimage.png");

// 查找图片中心位置
Point center = ScreenImageMatcher.findTemplateCenterOnScreen("myimage.png");

// 等待图片出现（最多等待30秒，每1秒检查一次）
Rectangle found = ScreenImageMatcher.waitForImageOnScreen("myimage.png", 1000, 30000);
```

#### MessageUtils - 消息输出

```java
import com.scriptrunner.tools.MessageUtils;

// 添加普通消息
MessageUtils.addMessage("脚本执行中...");

// 添加系统消息
MessageUtils.addSystemMessage("脚本已启动");
```

### 图片资源管理

脚本运行时会自动在当前目录创建 `images` 文件夹。将需要匹配的图片放入该文件夹即可。

支持的路径格式：
- `image.png` - 直接使用图片名
- `subfolder/image.png` - 子文件夹路径

## 项目结构

```
scriptrunner/
├── src/main/java/com/scriptrunner/
│   ├── ScriptRunnerApplication.java    # 主应用入口
│   ├── ScriptRunnerUI.java             # JavaFX 界面
│   ├── script/                         # 脚本相关
│   │   ├── Script.java                 # 脚本接口
│   │   ├── AbstractScript.java         # 抽象脚本基类
│   │   ├── ScriptComponent.java        # 脚本组件注解
│   │   ├── ScriptExecutionService.java # 脚本执行服务
│   │   └── LOLScript.java              # 示例脚本
│   └── tools/                          # 工具类
│       ├── RobotUtils.java             # 键盘鼠标工具
│       ├── ScreenImageMatcher.java     # 图片匹配工具
│       ├── MessageUtils.java           # 消息工具
│       └── ThreadPoolUtils.java        # 线程池工具
├── src/main/resources/
│   └── images/                         # 默认图片资源
├── target/                             # 编译输出目录
└── pom.xml                             # Maven 配置
```

## 界面说明

### 主界面

- **脚本列表**：显示所有已注册的脚本，点击可选中
- **执行按钮**：启动选中的脚本（脚本执行期间会禁用）
- **停止按钮**：停止正在执行的脚本
- **消息区域**：显示脚本执行日志和系统消息
- **状态指示器**：脚本执行时显示加载动画

## 配置说明

### Maven 依赖

项目使用以下主要依赖：

- Spring Boot 2.5.15
- JavaFX 11.0.2
- OpenCV 4.9.0
- SLF4J + Logback

### 日志配置

日志文件会输出到 `logs/scriptrunner.log`，配置文件位于 `src/main/resources/logback.xml`。

## 注意事项

1. 运行 EXE 文件需要目标机器安装 JRE 1.8+
2. 图片匹配功能需要正确放置图片到 `images` 文件夹
3. 脚本执行时会占用系统资源，请合理控制脚本逻辑
4. 建议在脚本中定期检查中断状态，以便及时响应停止请求

## License

MIT License

## 贡献

欢迎提交 Issue 和 Pull Request！
