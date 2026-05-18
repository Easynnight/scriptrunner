package com.scriptrunner.tools;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import org.opencv.core.*;
import org.opencv.core.Point;
import org.opencv.imgcodecs.Imgcodecs;
import org.opencv.imgproc.Imgproc;

import javax.imageio.ImageIO;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;

public class ScreenImageMatcher {

    private static final Logger logger = LoggerFactory.getLogger(ScreenImageMatcher.class);

    static {
        // 强制设置为非无头模式，确保图形环境可用
        System.setProperty("java.awt.headless", "false");
        // 加载OpenCV库
        System.loadLibrary(Core.NATIVE_LIBRARY_NAME);
        logger.info("OpenCV库加载成功！");
    }

    public static boolean isImageOnScreen(String templatePath, double threshold) {
        try {
            templatePath = resolveTemplatePath(templatePath);

            // 截取屏幕截图并转换为Mat对象
            BufferedImage screenshot = new Robot().createScreenCapture(new Rectangle(Toolkit.getDefaultToolkit().getScreenSize()));
            Mat screenshotMat = bufferedImageToMat(screenshot);

            // 加载目标图像并转换为灰度图
            Mat template = Imgcodecs.imread(templatePath, Imgcodecs.IMREAD_GRAYSCALE);
            if (template.empty()) {
                String errorMsg = "无法加载模板图片: " + templatePath;
//                ErrorHandler.handleError(errorMsg, null);
                throw new RuntimeException(errorMsg);
            }
            Mat grayScreenshot = new Mat();
            Imgproc.cvtColor(screenshotMat, grayScreenshot, Imgproc.COLOR_BGR2GRAY);

            // 执行模板匹配
            Mat result = new Mat();
            int matchMethod = Imgproc.TM_CCOEFF_NORMED; // 选择匹配方法
            Imgproc.matchTemplate(grayScreenshot, template, result, matchMethod);

            // 获取最佳匹配位置和得分
            Core.MinMaxLocResult mmr = Core.minMaxLoc(result);
            double maxVal = mmr.maxVal;

            // 根据阈值判断是否匹配成功
            if (maxVal >= threshold) {
                logger.debug("{} 匹配成功，得分: {}", templatePath, maxVal);
                return true;
            } else {
                logger.debug("{} 未找到匹配，最高得分: {}", templatePath, maxVal);
                return false;
            }
        } catch (AWTException | IOException e) {
            String errorMsg = "执行屏幕图像匹配时出错: " + e.getMessage();
//            ErrorHandler.handleError(errorMsg, e);
            throw new RuntimeException(errorMsg, e);
        }
    }

    /**
     * 解析模板图片路径，兼容不同环境和路径格式
     * <p>
     * 该方法会按以下优先级查找图片文件：
     * 1. 当前目录下的 images/ 文件夹
     * 2. 开发环境下的 src/main/resources/images/ 路径
     * 3. 直接使用原始路径（最后的尝试）
     * 
     * @param templatePath 模板图片的路径（支持多种格式）
     * @return 解析后的实际图片文件路径
     */
    private static String resolveTemplatePath(String templatePath) {
        // 兼容不同格式的路径
        String currentDir = System.getProperty("user.dir");
        
        // 移除路径前缀，只保留图片相对路径
        String relativePath = templatePath;
        if (relativePath.startsWith("src/main/resources/images/")) {
            relativePath = relativePath.substring("src/main/resources/images/".length());
        } else if (relativePath.startsWith("images/")) {
            relativePath = relativePath.substring("images/".length());
        }
        
        // 检查当前目录下的images文件夹
        String imagesPath = currentDir + File.separator + "images" + File.separator + relativePath;
        File file = new File(imagesPath);
        if (file.exists()) {
            return imagesPath;
        }
        
        // 检查开发环境下的资源路径
        String devPath = currentDir + File.separator + "src" + File.separator + "main" + File.separator + "resources" + File.separator + "images" + File.separator + relativePath;
        file = new File(devPath);
        if (file.exists()) {
            return devPath;
        }
        
        // 直接返回原始路径作为最后的尝试
        return templatePath;
    }


    private static Mat bufferedImageToMat(BufferedImage bi) throws IOException {
        // 将BufferedImage转换为字节数组
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        ImageIO.write(bi, "png", baos);
        byte[] byteArray = baos.toByteArray();

        // 将字节数组转换为Mat对象
        Mat mat = Imgcodecs.imdecode(new MatOfByte(byteArray), Imgcodecs.IMREAD_UNCHANGED);
        return mat;
    }

    /**
     * 在屏幕上查找模板图片的位置。
     *
     * @param templatePath 模板图片的路径
     * @return 如果找到匹配则返回匹配区域的矩形，否则返回null
     */
    public static Rectangle findTemplateOnScreen(String templatePath) throws AWTException, IOException {
        try {
            // 处理模板图片路径
            templatePath = resolveTemplatePath(templatePath);
            
            // 捕获屏幕截图
            Robot robot = new Robot();
            Rectangle screenRect = new Rectangle(Toolkit.getDefaultToolkit().getScreenSize());
            BufferedImage screenCapture = robot.createScreenCapture(screenRect);

            // 将BufferedImage转换为字节数组，然后加载到Mat对象中
            ByteArrayOutputStream baos = new ByteArrayOutputStream();
            ImageIO.write(screenCapture, "png", baos);
            byte[] imageBytes = baos.toByteArray();
            Mat screenshot = Imgcodecs.imdecode(new MatOfByte(imageBytes), Imgcodecs.IMREAD_COLOR);

            // 读取模板图片
            Mat template = Imgcodecs.imread(templatePath);
            if (template.empty()) {
                String errorMsg = "无法加载模板图片: " + templatePath;
//                ErrorHandler.handleError(errorMsg, null);
                throw new RuntimeException(errorMsg);
            }

            // 获取模板图片的高度和宽度
            int templateHeight = template.rows();
            int templateWidth = template.cols();

            // 创建一个空矩阵用于存储模板匹配的结果
            Mat result = new Mat();
            int result_cols = screenshot.cols() - template.cols() + 1;
            int result_rows = screenshot.rows() - template.rows() + 1;
            result.create(result_rows, result_cols, CvType.CV_32FC1);

            // 应用模板匹配方法
            Imgproc.matchTemplate(screenshot, template, result, Imgproc.TM_CCOEFF_NORMED);

            // 设置匹配阈值
            double threshold = 0.6;
            Core.MinMaxLocResult mmr = Core.minMaxLoc(result);

            // 如果找到匹配的位置
            if (mmr.maxVal >= threshold) {
                org.opencv.core.Point matchLocation = mmr.maxLoc;
                logger.info("模板图片在屏幕中的位置: ({}, {})", (int) matchLocation.x, (int) matchLocation.y);
                // 返回匹配区域的矩形
                return new Rectangle((int) matchLocation.x, (int) matchLocation.y, templateWidth, templateHeight);
            } else {
                logger.info("未找到匹配的模板图片: {}", templatePath);
                return null;
            }
        } catch (AWTException | IOException e) {
//            String errorMsg = "执行屏幕图像匹配时出错: " + e.getMessage();
//            ErrorHandler.handleError(errorMsg, e);
            throw e;
        }
    }

    /**
     * 在屏幕上查找模板图片的位置并返回其中心位置。
     *
     * @param templatePath 模板图片的名称
     * @return 如果找到匹配则返回模板图片中心位置的Point对象，否则返回null
     */
    public static Point findTemplateCenterOnScreen(String templatePath) {
        Rectangle matchRect = null;
        try {
            templatePath = resolveTemplatePath(templatePath);
            matchRect = findTemplateOnScreen(templatePath);
        } catch (AWTException e) {
//            logger.warn("执行屏幕截图时出错: {}", e.getMessage());
//            logger.debug("详细错误信息:", e);
//            throw new RuntimeException(e);
        } catch (IOException e) {
//            logger.warn("处理图像时出错: {}", e.getMessage());
//            logger.debug("详细错误信息:", e);
//            throw new RuntimeException(e);
        }
        if (matchRect != null) {
            // 计算模板图片中心位置
            double centerX = matchRect.x + matchRect.width / 2.0;
            double centerY = matchRect.y + matchRect.height / 2.0;
            logger.info("模板图片中心位置: ({}, {})");
            return new Point((int) centerX, (int) centerY);
        } else {
//            logger.info("未找到匹配的模板图片: {}", templatePath);
            return null;
        }
    }

    /**
     * 等待图片在屏幕上出现，直到超时
     * 
     * @param templatePath 模板图片的路径
     * @param intervalMs   每次尝试的间隔时间（毫秒）
     * @param timeoutMs    超时时间（毫秒），超过此时间仍未找到则返回null
     * @return 如果在超时前找到匹配则返回匹配区域的矩形，否则返回null
     */
    public static Rectangle waitForImageOnScreen(String templatePath, long intervalMs, long timeoutMs) {
        long startTime = System.currentTimeMillis();
        
        while (System.currentTimeMillis() - startTime < timeoutMs) {
            try {
                Rectangle result = findTemplateOnScreen(templatePath);
                if (result != null) {
                    logger.info("在 {} 毫秒内找到了模板图片: {}", System.currentTimeMillis() - startTime, templatePath);
                    return result;
                }
            } catch (AWTException | IOException e) {
                logger.debug("尝试匹配图片时发生错误: {}", e.getMessage());
            }
            
            try {
                Thread.sleep(intervalMs);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                logger.info("等待图片时线程被中断");
                return null;
            }
        }
        
        logger.info("超时 {} 毫秒仍未找到模板图片: {}", timeoutMs, templatePath);
        return null;
    }

    /**
     * 等待图片在屏幕上出现并返回其中心位置，直到超时
     * 
     * @param templatePath 模板图片的路径
     * @param intervalMs   每次尝试的间隔时间（毫秒）
     * @param timeoutMs    超时时间（毫秒）
     * @return 如果在超时前找到匹配则返回中心位置，否则返回null
     */
    public static Point waitForImageCenterOnScreen(String templatePath, long intervalMs, long timeoutMs) {
        Rectangle rect = waitForImageOnScreen(templatePath, intervalMs, timeoutMs);
        if (rect != null) {
            double centerX = rect.x + rect.width / 2.0;
            double centerY = rect.y + rect.height / 2.0;
            return new Point((int) centerX, (int) centerY);
        }
        return null;
    }

    public static void main(String[] args) throws Exception {

        Rectangle position = ScreenImageMatcher.findTemplateOnScreen("src/main/resources/images/zhanghaotest.png");
        if (position != null) {
            logger.info("找到了模板图片的位置：{}", position);
        } else {
            logger.info("未能找到模板图片。");
        }

        Point centerPosition = findTemplateCenterOnScreen("src/main/resources/images/zhanghaotest.png");
        if (centerPosition != null) {
            logger.info("找到了模板图片的中心位置：{}", centerPosition);
        }
    }

}