package com.scriptrunner.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.awt.*;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;

public class RobotUtils {

    private static final Logger logger = LoggerFactory.getLogger(RobotUtils.class);

    public static Robot robot;

    static {
        try {
            // 强制设置为非无头模式，确保图形环境可用
            System.setProperty("java.awt.headless", "false");
            GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
            if (ge.isHeadless()) {
                logger.warn("系统检测到无头环境，尝试强制启用图形模式...");
            }
            robot = new Robot();
            logger.info("Robot实例创建成功！");
        } catch (AWTException e) {
            logger.warn("无法创建Robot实例，错误: {}", e.getMessage());
            logger.debug("详细错误信息:", e);
        }
    }

    /**
     * 检查是否可以使用Robot
     *
     * @return 是否可以使用Robot
     */
    public static boolean isRobotAvailable() {
        return robot != null;
    }

    /**
     * 移动鼠标到指定位置
     *
     * @param x 横坐标
     * @param y 纵坐标
     * @throws RuntimeException 如果Robot不可用
     */
    public static void moveMouse(int x, int y) {
        if (robot != null) {
            robot.mouseMove(x, y);
            logger.debug("鼠标移动到位置: ({}, {})");
        } else {
            String errorMsg = "Robot不可用，无法移动鼠标。可能是在无头环境中运行或缺少图形设备访问权限。";
//            ErrorHandler.handleError(errorMsg, null);
            throw new RuntimeException(errorMsg);
        }
    }

    /**
     * 模拟鼠标左键点击
     *
     * @throws RuntimeException 如果Robot不可用
     */
    public static void clickMouseLeft() {
        if (robot != null) {
            robot.mousePress(InputEvent.BUTTON1_DOWN_MASK);
            robot.mouseRelease(InputEvent.BUTTON1_DOWN_MASK);
            logger.debug("执行鼠标左键点击");
        } else {
            String errorMsg = "Robot不可用，无法点击鼠标左键。可能是在无头环境中运行或缺少图形设备访问权限。";
//            ErrorHandler.handleError(errorMsg, null);
            throw new RuntimeException(errorMsg);
        }
    }

    /**
     * 模拟鼠标右键点击
     *
     * @throws RuntimeException 如果Robot不可用
     */
    public static void clickMouseRight() {
        if (robot != null) {
            robot.mousePress(InputEvent.BUTTON3_DOWN_MASK);
            robot.mouseRelease(InputEvent.BUTTON3_DOWN_MASK);
            logger.debug("执行鼠标右键点击");
        } else {
            String errorMsg = "Robot不可用，无法点击鼠标右键。可能是在无头环境中运行或缺少图形设备访问权限。";
//            ErrorHandler.handleError(errorMsg, null);
            throw new RuntimeException(errorMsg);
        }
    }

    /**
     * 模拟键盘按键
     *
     * @param keyCode 键码
     * @throws RuntimeException 如果Robot不可用
     */
    public static void pressKey(int keyCode) {
        if (robot != null) {
            try {
                robot.keyPress(keyCode);
                Thread.sleep(200);
                robot.keyRelease(keyCode);
                Thread.sleep(200);
                logger.debug("执行键盘按键: {}", keyCode);
            } catch (InterruptedException e) {
                throw new RuntimeException(e);
            }
        } else {
            String errorMsg = "Robot不可用，无法按下按键。可能是在无头环境中运行或缺少图形设备访问权限。";
//            ErrorHandler.handleError(errorMsg, null);
            throw new RuntimeException(errorMsg);
        }
    }

    /**
     * 模拟输入文本
     *
     * @param text 要输入的文本
     * @throws RuntimeException 如果Robot不可用
     */
    public static void typeText(String text) {
        if (robot != null) {
            for (char c : text.toCharArray()) {
                int keyCode = KeyEvent.getExtendedKeyCodeForChar(c);
                if (keyCode != KeyEvent.VK_UNDEFINED) {
                    robot.keyPress(keyCode);
                    robot.keyRelease(keyCode);
                }
            }
            logger.debug("执行文本输入: {}", text);
        } else {
            String errorMsg = "Robot不可用，无法输入文本。可能是在无头环境中运行或缺少图形设备访问权限。";
//            ErrorHandler.handleError(errorMsg, null);
            throw new RuntimeException(errorMsg);
        }
    }

    /**
     * 延迟执行
     *
     * @param milliseconds 延迟时间（毫秒）
     */
    public static void delay(int milliseconds) {
        if (robot != null) {
            robot.delay(milliseconds);
            logger.debug("执行延迟: {}毫秒", milliseconds);
        } else {
            // 如果Robot不可用，使用Thread.sleep
            try {
                Thread.sleep(milliseconds);
                logger.debug("执行Thread.sleep延迟: {}毫秒", milliseconds);
            } catch (InterruptedException e) {
                logger.warn("延迟执行被中断: {}", e.getMessage());
                logger.debug("详细错误信息:", e);
            }
        }
    }

}