package com.example.quanlysinhvien.bean.scope;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.ApplicationContext;

public class ScopeCheckerRunner implements CommandLineRunner {

    // Spring automatically injects ApplicationContext into this class (Stage 2)
    private final ApplicationContext context;

    public ScopeCheckerRunner(ApplicationContext context) {
        this.context = context;
    }

    // This method is called automatically when the application starts (Stage 4)
    @Override
    public void run(String... args) throws Exception {

        System.out.println("\n--- START SCOPE CHECK ---");

        // 1st request for Bean
        System.out.println("Request instance 1:");
        CounterService service1 = context.getBean(CounterService.class);
        System.out.println("  -> Service 1 Info: " + service1.getInfo());

        // 2nd request for Bean
        System.out.println("\nRequest instance 2:");
        CounterService service2 = context.getBean(CounterService.class);
        System.out.println("  -> Service 2 Info: " + service2.getInfo());

        System.out.println("\n--- COMPARISON RESULT ---");
        System.out.println("service1 == service2: " + (service1 == service2));
    }
}