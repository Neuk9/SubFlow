package com.subflow.global.init;

import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@RequiredArgsConstructor
@Component
@Profile("local")
public class DemoDataInitializer implements CommandLineRunner {

    private final DemoDataSeeder demoDataSeeder;

    @Override
    public void run(String... args) {
        demoDataSeeder.ensureDemoData();
    }
}
