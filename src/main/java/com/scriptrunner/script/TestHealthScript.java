package com.scriptrunner.script;

import com.scriptrunner.tools.RobotUtils;
import com.scriptrunner.tools.ScreenImageMatcher;
import org.opencv.core.Point;

import java.util.HashMap;
import java.util.Map;

@ScriptComponent
public class TestHealthScript extends AbstractScript {

    @Override
    public String getName() {
        return "testhealth";
    }

    @Override
    public String getDescription() {
        return "健康检查脚本，用于测试系统状态";
    }

    @Override
    protected Map<String, Object> doExecute(Map<String, Object> parameters){
        Map<String, Object> result = new HashMap<>();
        result.put("status", "OK");
        result.put("message", "系统健康状态良好");
        result.put("timestamp", System.currentTimeMillis());
        result.put("parameters", parameters);

        // 检查Robot是否可用
        checkInterrupt(); // 检查是否被中断
        if (RobotUtils.isRobotAvailable()) {
            checkInterrupt(); // 检查是否被中断
            try {
                // 尝试使用ScreenImageMatcher
                Point templateCenterOnScreen = ScreenImageMatcher.findTemplateCenterOnScreen("lolscript/zhaodaoduiju.png");
                checkInterrupt(); // 检查是否被中断
                if (templateCenterOnScreen != null) {
                    logger.info("找到匹配图片: x={}", templateCenterOnScreen.x);
                    result.put("robot_status", "Robot操作执行成功");
                } else {
                    result.put("robot_status", "未找到匹配的模板图片");
                }
            } catch (Exception e) {
                throw new RuntimeException("执行ScreenImageMatcher时出错: " + e.getMessage(), e);
            }
        } else {
            throw new RuntimeException("Robot不可用，无法执行屏幕操作。可能是在无头环境中运行或缺少图形设备访问权限。");
        }

        checkInterrupt(); // 检查是否被中断
        return result;
    }

}