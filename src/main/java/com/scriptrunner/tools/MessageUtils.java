package com.scriptrunner.tools;

import javafx.application.Platform;
import javafx.scene.control.TextArea;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * 消息工具类
 * 用于在消息框中添加系统消息
 */
public class MessageUtils {

    private static final Logger logger = LoggerFactory.getLogger(MessageUtils.class);

    private static TextArea messageTextArea;

    /**
     * 设置消息文本区域
     *
     * @param textArea 文本区域
     */
    public static void setMessageTextArea(TextArea textArea) {
        messageTextArea = textArea;
        logger.info("消息文本区域已设置");
    }

    /**
     * 添加消息
     *
     * @param message 消息内容
     */
    public static void addMessage(String message) {
        if (messageTextArea != null) {
            Platform.runLater(() -> {
                messageTextArea.appendText(message + "\n");
            });
            logger.debug("添加消息: {}", message);
        } else {
            logger.warn("消息文本区域未设置，无法添加消息: {}", message);
        }
    }


    /**
     * 添加系统消息
     *
     * @param message 消息内容
     */
    public static void addSystemMessage(String message) {
        if (messageTextArea != null) {
            Platform.runLater(() -> {
                messageTextArea.appendText("[系统消息] " + message + "\n");
            });
            logger.info("添加系统消息: {}", message);
        } else {
            logger.warn("消息文本区域未设置，无法添加系统消息: {}", message);
        }
    }

    /**
     * 添加脚本开始执行消息
     *
     * @param scriptName 脚本名称
     */
    public static void addScriptStartMessage(String scriptName) {
        logger.info("脚本开始执行: {}", scriptName);
        addSystemMessage("脚本 " + scriptName + " 开始执行");
    }

    /**
     * 添加脚本正在关闭消息
     *
     * @param scriptName 脚本名称
     */
    public static void addScriptClosingMessage(String scriptName) {
        logger.info("脚本正在关闭: {}", scriptName);
        addSystemMessage("脚本 " + scriptName + " 正在关闭中...");
    }

    /**
     * 添加脚本已停止消息
     *
     * @param scriptName 脚本名称
     */
    public static void addScriptStoppedMessage(String scriptName) {
        logger.info("脚本已停止: {}", scriptName);
        addSystemMessage("脚本 " + scriptName + " 已停止");
    }

    /**
     * 添加脚本执行完成消息
     *
     * @param scriptName 脚本名称
     */
    public static void addScriptCompletedMessage(String scriptName) {
        logger.info("脚本执行完成: {}", scriptName);
        addSystemMessage("脚本 " + scriptName + " 执行完成");
    }

    /**
     * 添加错误消息
     *
     * @param message 错误消息
     */
    public static void addErrorMessage(String message) {
        if (messageTextArea != null) {
            Platform.runLater(() -> {
                messageTextArea.appendText("[错误消息] " + message + "\n");
            });
            logger.error("添加错误消息: {}", message);
        } else {
            logger.error("消息文本区域未设置，无法添加错误消息: {}", message);
        }
    }

}