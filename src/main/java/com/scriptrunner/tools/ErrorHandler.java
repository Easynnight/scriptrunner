package com.scriptrunner.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import javafx.application.Platform;
import javafx.scene.control.Alert;

public class ErrorHandler {

    private static final Logger logger = LoggerFactory.getLogger(ErrorHandler.class);
    private static ErrorCallback errorCallback;

    /**
     * 错误回调接口，用于自定义错误处理逻辑
     */
    public interface ErrorCallback {
        void onError(String message, Exception e);
    }

    /**
     * 设置错误回调
     * @param callback 错误回调
     */
    public static void setErrorCallback(ErrorCallback callback) {
        errorCallback = callback;
    }

    /**
     * 处理错误
     * @param message 错误信息
     * @param e 异常对象
     */
    public static void handleError(String message, Exception e) {
        logger.error(message, e);

        if (errorCallback != null) {
            // 使用自定义回调处理错误
            errorCallback.onError(message, e);
        } else {
            // 默认处理方式：打印错误信息
            System.err.println("错误: " + message);
            if (e != null) {
                e.printStackTrace();
            }
        }
    }

    /**
     * 显示错误弹框（需要在JavaFX应用中调用）
     * @param title 弹框标题
     * @param message 错误信息
     */
    public static void showErrorAlert(String title, String message) {
        Platform.runLater(() -> {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle(title);
            alert.setContentText(message);
            alert.showAndWait();
        });
    }

}