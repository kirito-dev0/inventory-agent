package com.inventory.biz.infra.config;

import com.inventory.biz.domain.demo.DemoResetService;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

@Component
public class BizStartup implements ApplicationRunner {
    private final DemoResetService demoResetService;

    public BizStartup(DemoResetService demoResetService) {
        this.demoResetService = demoResetService;
    }

    @Override
    public void run(ApplicationArguments args) {
        demoResetService.runSchema();
        demoResetService.seedIfEmpty();
    }
}
