package com.scriptrunner.script;

import java.util.Map;

public interface Script {
    String getName();
    String getDescription();
    Map<String, Object> execute(Map<String, Object> parameters);
    void interrupt();
    boolean isRunning();

}