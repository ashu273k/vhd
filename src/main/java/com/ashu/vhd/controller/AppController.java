package com.ashu.vhd.controller;

import com.ashu.vhd.config.AppConfig;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class AppController {

    @Autowired
    private AppConfig appConfig;

    @GetMapping("/info")
    public Map<String, Object> getAppInfo(){
        return Map.of("name", appConfig.getName(),
                "description", appConfig.getDescription(),
                "version", appConfig.getVersion(),
                "maintainer", Map.of(
                        "name", appConfig.getMaintainer().getName(),
                        "email", appConfig.getMaintainer().getEmail()
                             )
        );
    }

}
