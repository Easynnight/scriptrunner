package com.scriptrunner.script;

import com.scriptrunner.tools.MessageUtils;
import com.scriptrunner.tools.RobotUtils;
import com.scriptrunner.tools.ScreenImageMatcher;
import org.opencv.core.Point;

import java.util.Map;

@ScriptComponent
public class LOLScript extends AbstractScript {
    @Override
    protected Map<String, Object> doExecute(Map<String, Object> parameters) {
        //间隔时间
        int delay = 2000;

        try {
            delay = parameters.get("delay") == null ? 2000 : Integer.parseInt(parameters.get("waitTime").toString());
        } catch (Exception ignored) {
            logger.warn(ignored.getMessage(), ignored);
        }

        MessageUtils.addSystemMessage("间隔时间为：" + delay + "ms");

        while (true) {
            checkInterrupt();
            //判断是否有对局图标
            boolean imageOnScreen = ScreenImageMatcher.isImageOnScreen("lolscript/zhaodaoduiju.png", 0.6);
            if (imageOnScreen) {

                Point templateCenterOnScreen = ScreenImageMatcher.findTemplateCenterOnScreen("lolscript/jieshou.png");
                if (templateCenterOnScreen != null) {
                    RobotUtils.moveMouse((int) templateCenterOnScreen.x, (int) templateCenterOnScreen.y);
                    RobotUtils.clickMouseLeft();
                    MessageUtils.addMessage("找到对局");
                }
            } else {
                MessageUtils.addMessage("未找到对局");
            }
            safeDelay(delay);
        }
    }

    @Override
    public String getName() {
        return "lol自动寻找对局";
    }

    @Override
    public String getDescription() {
        return "lol自动寻找对局";
    }
}
