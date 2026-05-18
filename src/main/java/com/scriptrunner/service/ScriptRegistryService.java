package com.scriptrunner.service;

import com.scriptrunner.script.Script;
import com.scriptrunner.script.ScriptComponent;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.stereotype.Service;

import javax.annotation.PostConstruct;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;

@Service
public class ScriptRegistryService {

    @Autowired
    private ApplicationContext applicationContext;

    private Map<String, Script> scriptMap = new HashMap<>();

    @PostConstruct
    public void init() {
        // 扫描所有带有@ScriptComponent注解的Bean
        Map<String, Object> scriptBeans = applicationContext.getBeansWithAnnotation(ScriptComponent.class);
        for (Object bean : scriptBeans.values()) {
            if (bean instanceof Script) {
                Script script = (Script) bean;
                scriptMap.put(script.getName(), script);
            }
        }
    }

    public Map<String, Script> getScripts() {
        return scriptMap;
    }

    public Script getScript(String name) {
        return scriptMap.get(name);
    }

    public void registerScript(Script script) {
        scriptMap.put(script.getName(), script);
    }

    public void unregisterScript(String name) {
        scriptMap.remove(name);
    }

}