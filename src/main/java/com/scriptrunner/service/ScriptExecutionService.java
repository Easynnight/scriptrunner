package com.scriptrunner.service;

import com.scriptrunner.script.Script;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ScriptExecutionService {

    private static final Logger logger = LoggerFactory.getLogger(ScriptExecutionService.class);

    @Autowired
    private ScriptRegistryService scriptRegistryService;

    private volatile Script currentRunningScript;
    private volatile String currentRunningScriptName;

    public Map<String, Object> executeScript(String scriptName, Map<String, Object> parameters) {
        Script script = scriptRegistryService.getScript(scriptName);
        if (script == null) {
            throw new IllegalArgumentException("Script not found: " + scriptName);
        }
        currentRunningScript = script;
        currentRunningScriptName = scriptName;
        try {
            return script.execute(parameters);
        } finally {
            currentRunningScript = null;
            currentRunningScriptName = null;
        }
    }

    public void stopScript() {
        if (currentRunningScript != null) {
            logger.info("停止脚本: {}", currentRunningScriptName);
            currentRunningScript.interrupt();
            // 不立即清理，让脚本执行完成后在finally中清理
        }
    }

    public boolean isScriptRunning() {
        return currentRunningScript != null && currentRunningScript.isRunning();
    }

    public String getCurrentRunningScriptName() {
        return currentRunningScriptName;
    }

}