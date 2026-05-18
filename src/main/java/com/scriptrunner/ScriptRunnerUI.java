package com.scriptrunner;

import com.scriptrunner.script.Script;
import com.scriptrunner.service.ScriptExecutionService;
import com.scriptrunner.service.ScriptManagementService;
import com.scriptrunner.tools.MessageUtils;
import com.scriptrunner.tools.ThreadPoolUtils;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import org.springframework.context.ApplicationContext;

import java.util.HashMap;
import java.util.Map;

/**
 * 脚本运行器UI类
 * 负责显示脚本列表、执行脚本、停止脚本等用户界面操作
 */
public class ScriptRunnerUI extends Application {

    // 脚本管理服务，用于获取脚本列表
    private ScriptManagementService scriptManagementService;
    // 脚本执行服务，用于执行和停止脚本
    private ScriptExecutionService scriptExecutionService;

    // 脚本列表视图
    private ListView<HBox> scriptListView;
    // 结果显示文本区域
    private TextArea resultTextArea;
    // 参数输入字段
    private TextField parameterField;
    // 执行按钮
    private Button executeButton;
    // 脚本名称到列表项的映射
    private Map<String, HBox> scriptItemMap = new HashMap<>();
    // 脚本名称到原始背景颜色的映射
    private Map<String, String> scriptBackgroundColorMap = new HashMap<>();
    // 脚本索引到选中状态的映射
    private Map<Integer, Boolean> selectedIndexMap = new HashMap<>();
    // 当前运行的脚本名称
    private String currentRunningScriptName = null;

    // Spring应用上下文
    private static ApplicationContext context;

    /**
     * 设置Spring应用上下文
     * @param ctx Spring应用上下文
     */
    public static void setContext(ApplicationContext ctx) {
        context = ctx;
    }

    /**
     * 启动UI界面
     * @param primaryStage 主舞台
     */
    @Override
    public void start(Stage primaryStage) {
        // 设置错误处理回调，用于显示工具类的错误信息
        com.scriptrunner.tools.ErrorHandler.setErrorCallback((message, e) -> {
            Platform.runLater(() -> {
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("错误");
                alert.setContentText("执行脚本时出错：" + message);
                alert.showAndWait();
            });
        });

        // 使用已初始化的Spring上下文，获取服务实例
        scriptManagementService = context.getBean(ScriptManagementService.class);
        scriptExecutionService = context.getBean(ScriptExecutionService.class);

        // 创建主布局 - 使用BorderPane，分为左右两部分
        BorderPane root = new BorderPane();

        // 创建左侧面板组
        VBox leftPanel = new VBox();
        
        // ==================== 脚本列表面板 ====================
        // 创建顶部面板（脚本列表）
        VBox scriptListPanel = new VBox();
        scriptListPanel.setPadding(new Insets(10)); // 设置内边距
        scriptListPanel.setSpacing(10); // 设置组件间距
        scriptListPanel.setStyle("-fx-background-color: #f0f0f0;"); // 设置背景色

        // 创建脚本列表标题
        Label scriptListLabel = new Label("脚本列表");
        scriptListLabel.setStyle("-fx-font-weight: bold;"); // 加粗显示

        // 创建脚本列表视图
        scriptListView = new ListView<>();
        scriptListView.setPrefHeight(300); // 设置高度

        // 加载脚本列表数据
        loadScriptList();

        // 添加脚本列表项的点击事件处理
        // scriptListView.setOnMouseClicked(event -> {
        //     if (event.getClickCount() == 1) {
        //         // 获取点击位置的索引
        //         int clickedIndex = (int) (event.getY() / scriptListView.getFixedCellSize());
        //         // 确保索引在有效范围内
        //         if (clickedIndex >= 0 && clickedIndex < scriptListView.getItems().size()) {
        //             // 清除之前的选中状态
        //             clearAllSelections();
        //             // 设置新的选中状态
        //             setItemSelected(clickedIndex, true);
        //             // 选中新项
        //             scriptListView.getSelectionModel().select(clickedIndex);
        //         }
        //     }
        // });

        // 将组件添加到脚本列表面板
        scriptListPanel.getChildren().addAll(scriptListLabel, scriptListView);
        
        // ==================== 参数配置面板 ====================
        // 创建中间面板（参数配置）
        VBox parameterPanel = new VBox();
        parameterPanel.setPadding(new Insets(10));
        parameterPanel.setSpacing(10);
        parameterPanel.setStyle("-fx-background-color: #e0e0e0;");

        // 创建参数配置标题
        Label parameterLabel = new Label("参数配置");
        parameterLabel.setStyle("-fx-font-weight: bold;");

        // 创建参数输入字段
        parameterField = new TextField();
        parameterField.setPromptText("输入参数，格式：key1=value1,key2=value2"); // 设置提示文本

        // 将组件添加到参数配置面板
        parameterPanel.getChildren().addAll(parameterLabel, parameterField);
        
        // ==================== 执行控制面板 ====================
        // 创建底部面板（执行控制）
        HBox executionPanel = new HBox();
        executionPanel.setPadding(new Insets(10));
        executionPanel.setSpacing(10);
        executionPanel.setStyle("-fx-background-color: #d0d0d0;");

        // 创建执行脚本按钮
        executeButton = new Button("执行脚本");
        executeButton.setOnAction(e -> executeSelectedScript()); // 设置点击事件

        // 创建停止脚本按钮
        Button stopButton = new Button("停止脚本");
        stopButton.setOnAction(e -> stopScript()); // 设置点击事件

        // 创建刷新列表按钮
        Button refreshButton = new Button("刷新列表");
        refreshButton.setOnAction(e -> loadScriptList()); // 设置点击事件

        // 将按钮添加到执行控制面板
        executionPanel.getChildren().addAll(executeButton, stopButton, refreshButton);

        // 将三个面板添加到左侧面板组
        leftPanel.getChildren().addAll(scriptListPanel, parameterPanel, executionPanel);

        // ==================== 结果显示面板 ====================
        // 创建右侧面板（结果显示）
        VBox resultPanel = new VBox();
        resultPanel.setPadding(new Insets(10));
        resultPanel.setSpacing(10);
        resultPanel.setStyle("-fx-background-color: #f5f5f5;");

        // 创建结果显示标题
        Label resultLabel = new Label("执行结果");
        resultLabel.setStyle("-fx-font-weight: bold;");

        // 创建结果显示文本区域
        resultTextArea = new TextArea();
        resultTextArea.setPrefHeight(300); // 设置高度
        resultTextArea.setEditable(false); // 设置为只读

        // 初始化消息工具类，设置消息显示的文本区域
        MessageUtils.setMessageTextArea(resultTextArea);

        // 将组件添加到结果显示面板
        resultPanel.getChildren().addAll(resultLabel, resultTextArea);

        // 将左右面板添加到主布局
        root.setLeft(leftPanel);
        root.setRight(resultPanel);

        // 创建场景，设置窗口大小为800x500
        Scene scene = new Scene(root, 800, 500);

        // 设置舞台（窗口）
        primaryStage.setTitle("脚本运行器"); // 设置窗口标题
        primaryStage.setScene(scene); // 设置场景
        primaryStage.show(); // 显示窗口
    }

    /**
     * 创建脚本列表项
     * @param scriptName 脚本名称
     * @param index 脚本索引，用于设置不同的背景颜色
     * @return 包含脚本名称和进度指示器的HBox
     */
    private HBox createScriptListItem(String scriptName, int index) {
        // 创建水平布局容器
        HBox hbox = new HBox();
        hbox.setSpacing(10); // 设置组件间距
        hbox.setAlignment(javafx.geometry.Pos.CENTER_LEFT); // 设置对齐方式
        hbox.setId(scriptName); // 设置ID为脚本名称，用于后续查找

        // 不同索引使用不同的背景颜色，循环使用12种颜色
        String[] backgroundColors = {
            "#FFEBEE", "#E3F2FD", "#E8F5E9", "#FFF3E0", 
            "#F3E5F5", "#E0F7FA", "#FFF8E1", "#FCE4EC",
            "#E8EAF6", "#EFEBE9", "#F1F8E9", "#FBE9E7"
        };
        String bgColor = backgroundColors[index % backgroundColors.length];
        hbox.setStyle("-fx-background-color: " + bgColor + "; -fx-padding: 5 10 5 10;"); // 设置背景色和内边距
        
        // 存储原始背景颜色，用于后续恢复
        scriptBackgroundColorMap.put(scriptName, bgColor);

        // 创建脚本名称标签
        Label nameLabel = new Label(scriptName);
        nameLabel.setStyle("-fx-font-size: 14px;"); // 设置字体大小

        // 创建加载状态指示器
        ProgressIndicator progressIndicator = new ProgressIndicator();
        progressIndicator.setVisible(false); // 默认隐藏
        progressIndicator.setPrefSize(24, 24); // 设置合适的大小
        progressIndicator.setStyle("-fx-progress-color: #4CAF50; -fx-background-color: transparent;"); // 透明背景，绿色进度条

        // 将标签和进度指示器添加到布局容器
        hbox.getChildren().addAll(nameLabel, progressIndicator);

        return hbox;
    }

    /**
     * 加载脚本列表
     */
    private void loadScriptList() {
        scriptListView.getItems().clear();
        scriptItemMap.clear();
        scriptBackgroundColorMap.clear();
        selectedIndexMap.clear();
        Map<String, Script> scripts = scriptManagementService.getAllScripts();
        int index = 0;
        for (String scriptName : scripts.keySet()) {
            HBox listItem = createScriptListItem(scriptName, index);
            scriptListView.getItems().add(listItem);
            scriptItemMap.put(scriptName, listItem);
            selectedIndexMap.put(index, false); // 初始化所有项为未选中状态
            index++;
        }
    }
    
    /**
     * 获取脚本的原始背景颜色
     * @param scriptName 脚本名称
     * @return 背景颜色
     */
    private String getOriginalBackgroundColor(String scriptName) {
        return scriptBackgroundColorMap.getOrDefault(scriptName, "#F0F0F0");
    }

    /**
     * 设置指定索引的列表项的选中状态
     * @param index 列表项索引
     * @param selected 是否选中
     */
    // private void setItemSelected(int index, boolean selected) {
    //     if (index >= 0 && index < scriptListView.getItems().size()) {
    //         HBox hbox = scriptListView.getItems().get(index);
    //         selectedIndexMap.put(index, selected);
    //         Platform.runLater(() -> {
    //             if (hbox.getChildren().size() > 0) {
    //                 Label nameLabel = (Label) hbox.getChildren().get(0);
    //                 if (selected) {
    //                     // 选中状态：加深背景色和文字颜色
    //                     nameLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: #000000;"); // 黑色，加粗
    //                     hbox.setStyle("-fx-background-color: #E0E0E0; -fx-padding: 5 10 5 10; -fx-border-color: #000000; -fx-border-width: 2; -fx-border-radius: 4;"); // 浅灰色背景，带黑色边框
    //                 } else {
    //                     // 非选中状态：恢复原始样式
    //                     String scriptName = hbox.getId();
    //                     nameLabel.setStyle("-fx-font-size: 14px;");
    //                     hbox.setStyle("-fx-background-color: " + getOriginalBackgroundColor(scriptName) + "; -fx-padding: 5 10 5 10;");
    //                 }
    //             }
    //         });
    //     }
    // }

    /**
     * 清除所有列表项的选中状态
     */
    // private void clearAllSelections() {
    //     for (int i = 0; i < scriptListView.getItems().size(); i++) {
    //         setItemSelected(i, false);
    //     }
    // }

    /**
     * 设置脚本加载状态
     * @param scriptName 脚本名称
     * @param loading 是否加载中
     */
    private void setScriptLoading(String scriptName, boolean loading) {
        setScriptLoading(scriptName, loading, false);
    }

    /**
     * 设置脚本加载状态
     * @param scriptName 脚本名称
     * @param loading 是否加载中
     * @param isClosing 是否正在关闭
     */
    private void setScriptLoading(String scriptName, boolean loading, boolean isClosing) {
        // 获取脚本对应的列表项
        HBox hbox = scriptItemMap.get(scriptName);
        if (hbox != null) {
            // 在JavaFX应用线程中更新UI
            Platform.runLater(() -> {
                // 处理加载指示器
                if (hbox.getChildren().size() > 1) {
                    ProgressIndicator progress = (ProgressIndicator) hbox.getChildren().get(1);
                    progress.setVisible(loading); // 显示或隐藏加载指示器
                    progress.setDisable(false); // 确保加载图标不被禁用
                    if (isClosing) {
                        // 正在关闭状态：设置为深红色
                        progress.setStyle("-fx-progress-color: #C62828; -fx-background-color: transparent;"); // 深红色，透明背景
                    } else {
                        // 执行中状态：设置为深绿色
                        progress.setStyle("-fx-progress-color: #2E7D32; -fx-background-color: transparent;"); // 深绿色，透明背景
                    }
                }
                
                // 处理脚本名称标签
                if (hbox.getChildren().size() > 0) {
                    Label nameLabel = (Label) hbox.getChildren().get(0);
                    if (loading) {
                        // 加载中状态
                        if (isClosing) {
                            // 正在关闭状态
                            nameLabel.setText(scriptName + " [正在关闭...]");
                            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #B71C1C; -fx-font-weight: bold; -fx-background-color: #FFEBEE;"); // 深红色，加粗，背景色
                            // 加深背景色，添加红色边框
                            hbox.setStyle("-fx-background-color: #FFCDD2; -fx-padding: 5 10 5 10; -fx-border-color: #EF5350; -fx-border-width: 2; -fx-border-radius: 4;"); // 更深的红色背景，带边框
                        } else {
                            // 执行中状态
                            nameLabel.setText(scriptName + " [执行中...]");
                            nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: #0D4717; -fx-font-weight: bold; -fx-background-color: #C8E6C9;"); // 更深的绿色，加粗，背景色
                            // 加深背景色，添加绿色边框
                            hbox.setStyle("-fx-background-color: #81C784; -fx-padding: 5 10 5 10; -fx-border-color: #388E3C; -fx-border-width: 2; -fx-border-radius: 4;"); // 更深的绿色背景，带边框
                        }
                    } else {
                        // 非加载状态：恢复原始状态
                        nameLabel.setText(scriptName); // 恢复原始文本
                        nameLabel.setStyle("-fx-font-size: 14px; -fx-text-fill: black;"); // 恢复原始样式
                        // 恢复原始背景色
                        hbox.setStyle("-fx-background-color: " + getOriginalBackgroundColor(scriptName) + "; -fx-padding: 5 10 5 10;");
                    }
                }
            });
        }
    }

    /**
     * 执行选中的脚本
     */
    private void executeSelectedScript() {
        // 获取选中的脚本列表项
        HBox selectedItem = scriptListView.getSelectionModel().getSelectedItem();
        if (selectedItem == null) {
            // 没有选择脚本，显示提示
            showAlert("提示", "请选择要执行的脚本");
            return;
        }

        // 获取选中的脚本名称
        final String selectedScriptName = selectedItem.getId();

        // 记录当前运行的脚本名称
        currentRunningScriptName = selectedScriptName;

        // 禁用执行按钮，防止重复执行
        Platform.runLater(() -> {
            executeButton.setDisable(true);
        });

        // 设置加载状态（在禁用脚本列表之前），显示加载图标
        setScriptLoading(selectedScriptName, true);

        // 禁用脚本列表选择，防止选择其他脚本，但保持加载图标可见 执行中可以继续选择其他脚本
        // Platform.runLater(() -> {
        //     scriptListView.setDisable(true);
        //     // 确保加载图标仍然可见
        //     HBox hbox = scriptItemMap.get(selectedScriptName);
        //     if (hbox != null && hbox.getChildren().size() > 1) {
        //         ProgressIndicator progress = (ProgressIndicator) hbox.getChildren().get(1);
        //         progress.setDisable(false);
        //     }
        // });

        // 解析参数
        Map<String, Object> parameters = parseParameters(parameterField.getText());

        // 显示脚本开始执行的消息
        MessageUtils.addScriptStartMessage(selectedScriptName);
        
        // 执行脚本（使用线程池，避免阻塞UI）
        ThreadPoolUtils.getInstance().execute(() -> {
            try {
                // 调用脚本执行服务执行脚本
                Map<String, Object> result = scriptExecutionService.executeScript(selectedScriptName, parameters);
                // 在JavaFX应用线程中更新UI，显示执行结果
                Platform.runLater(() -> {
                    displayResult(result);
                    MessageUtils.addScriptCompletedMessage(selectedScriptName);
                });
            } catch (Exception e) {
                // 处理异常
                final String errorMessage = e.getMessage() != null ? e.getMessage() : "未知错误";
                // 不将脚本中断视为错误，而是显示停止成功的消息
                if (errorMessage.equals("脚本执行被中断")) {
                    Platform.runLater(() -> {
                        MessageUtils.addScriptStoppedMessage(selectedScriptName);
                    });
                } else {
                    // 显示错误提示
                    Platform.runLater(() -> {
                        showAlert("错误", "执行脚本时出错：" + errorMessage);
                    });
                }
            } finally {
                // 移除加载状态
                setScriptLoading(selectedScriptName, false);
                currentRunningScriptName = null;
                
                // 启用执行按钮和脚本列表选择
                Platform.runLater(() -> {
                    executeButton.setDisable(false);
                    scriptListView.setDisable(false);
                });
            }
        });
    }

    /**
     * 解析参数字符串
     * @param parameterString 参数字符串，格式：key1=value1,key2=value2
     * @return 解析后的参数Map
     */
    private Map<String, Object> parseParameters(String parameterString) {
        Map<String, Object> parameters = new HashMap<>();
        if (parameterString != null && !parameterString.isEmpty()) {
            String[] pairs = parameterString.split(",");
            for (String pair : pairs) {
                String[] keyValue = pair.split("=");
                if (keyValue.length == 2) {
                    parameters.put(keyValue[0].trim(), keyValue[1].trim());
                }
            }
        }
        return parameters;
    }

    /**
     * 显示执行结果
     * @param result 执行结果Map
     */
    private void displayResult(Map<String, Object> result) {
        StringBuilder sb = new StringBuilder();
        if (result != null) {
            for (Map.Entry<String, Object> entry : result.entrySet()) {
                sb.append(entry.getKey()).append(": " ).append(entry.getValue()).append("\n");
            }
        } else {
//            sb.append("执行结果: 无\n");
        }
        resultTextArea.setText(sb.toString());
    }

    /**
     * 显示提示框
     * @param title 标题
     * @param message 消息内容
     */
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setContentText(message);
        alert.showAndWait();
    }

    /**
     * 停止脚本
     */
    private void stopScript() {
        try {
            if (currentRunningScriptName != null) {
                setScriptLoading(currentRunningScriptName, true, true);
            }
            scriptExecutionService.stopScript();
            // 在消息框中显示"脚本正在关闭中"
            MessageUtils.addScriptClosingMessage(currentRunningScriptName);
        } catch (Exception e) {
            String errorMessage = e.getMessage();
            if (errorMessage == null) {
                errorMessage = "未知错误";
            }
            showAlert("错误", "停止脚本时出错：" + errorMessage);
        }
    }

    /**
     * 主方法
     * @param args 命令行参数
     */
    public static void main(String[] args) {
        launch(args);
    }

}