package com.scriptrunner;

import javafx.application.Application;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.ComponentScan;

@SpringBootApplication
@ComponentScan(basePackages = "com.scriptrunner")
public class ScriptRunnerApplication {

    public static void main(String[] args) {
        // 自动创建images文件夹
        createImagesFolder();
        
        // 先启动Spring Boot上下文
        ApplicationContext context = org.springframework.boot.SpringApplication.run(ScriptRunnerApplication.class, args);
        // 将上下文传递给ScriptRunnerUI
        ScriptRunnerUI.setContext(context);
        // 然后启动JavaFX应用
        Application.launch(ScriptRunnerUI.class, args);
    }
    
    /**
     * 自动创建images文件夹
     */
    private static void createImagesFolder() {
        // 获取当前工作目录
        String currentDir = System.getProperty("user.dir");
        java.io.File imagesDir = new java.io.File(currentDir, "images");
        
        if (!imagesDir.exists()) {
            if (imagesDir.mkdirs()) {
                System.out.println("[信息] 自动创建了images文件夹: " + imagesDir.getAbsolutePath());
            } else {
                System.out.println("[警告] 无法创建images文件夹: " + imagesDir.getAbsolutePath());
            }
        }
    }

}