package com.scriptrunner.service;

import com.scriptrunner.script.Script;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class ScriptManagementService {

    @Autowired
    private ScriptRegistryService scriptRegistryService;

    public Map<String, Script> getAllScripts() {
        return scriptRegistryService.getScripts();
    }

    public Script getScriptByName(String name) {
        return scriptRegistryService.getScript(name);
    }

}
