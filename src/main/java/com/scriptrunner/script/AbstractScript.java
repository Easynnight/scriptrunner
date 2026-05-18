package com.scriptrunner.script;

import com.scriptrunner.tools.MessageUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Map;

public abstract class AbstractScript implements Script {

    protected Logger logger = LoggerFactory.getLogger(getClass());
    private volatile boolean running = false;
    private volatile boolean interrupted = false;

    @Override
    public final Map<String, Object> execute(Map<String, Object> parameters) {
        running = true;
        interrupted = false;
        if (parameters != null) {
            for (Map.Entry<String, Object> entry : parameters.entrySet()) {
                MessageUtils.addSystemMessage("执行参数 " + entry.getKey() + ": " + entry.getValue());
            }
        }
        logger.info("开始执行脚本: {}", getName());
        try {
            return doExecute(parameters);
        } finally {
            running = false;
            logger.info("脚本执行结束: {}", getName());
        }
    }

    /**
     * 子类实现具体的执行逻辑
     */
    protected abstract Map<String, Object> doExecute(Map<String, Object> parameters);

    @Override
    public void interrupt() {
        logger.info("脚本中断请求: {}", getName());
        interrupted = true;
        running = false;
    }

    @Override
    public boolean isRunning() {
        return running;
    }

    public boolean isInterrupted() {
        return interrupted;
    }

    protected void checkInterrupt() {
        if (interrupted) {
            throw new RuntimeException("脚本执行被中断");
        }
    }

    protected void safeDelay(long milliseconds) {
        try {
            for (int i = 0; i < milliseconds / 100; i++) {
                checkInterrupt();
                Thread.sleep(100);
            }
            checkInterrupt();
            Thread.sleep(milliseconds % 100);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new RuntimeException("脚本执行被中断", e);
        }
    }

}