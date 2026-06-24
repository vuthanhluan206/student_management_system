package com.example.quanlysinhvien.bean.lifecycle;

import org.springframework.beans.factory.InitializingBean;

import jakarta.annotation.PostConstruct;

public class DatabaseConnector implements InitializingBean {

    // Property will be set (DI) before Custom Init is called
    private String connectionUrl = "unknown";
    private boolean driverLoaded = false;

    public DatabaseConnector() {
        System.out.println("==============================================================");
        System.out.println("Step 1: Constructor (Instantiation) - Bean has been created.");
        System.out.println("Init Connection URL value = " + this.connectionUrl);
        System.out.println();
    }

    // Setter to simulate DI (Stage 2)
    public void setConnectionUrl(String connectionUrl) {
        this.connectionUrl = connectionUrl;
        System.out.println("Step 2: Dependency Injection (DI) - Connection URL has been set. ");
        System.out.println("Current Connection URL value = " + this.connectionUrl);
        System.out.println();
    }

    /*
     * METHOD 1: Using @PostConstruct Annotation (Modern, preferred method)
     */
    @PostConstruct
    public void postConstructInitialization() {
        System.out.println("Step 3 (1): @PostConstruct - Ready to open connection to " + connectionUrl);
    }

    /*
     * METHOD 2: Using InitializingBean Interface (Usually not recommended because of coupling with Spring)
     */
    @Override
    public void afterPropertiesSet() throws Exception {
        System.out.println("Step 3 (2): InitializingBean.afterPropertiesSet() - Configuring...");
    }

    /*
     * METHOD 3: Using initMethod (Called via Java config or XML)
     */
    public void customInitMethod() {
        System.out.println("\n[3. Custom Initialization] Starting customInitMethod...");

        // **IMPORTANT BUSINESS LOGIC:**

        // 1. Check validity of injected property (DI)
        if (connectionUrl == null || !connectionUrl.startsWith("jdbc:")) {
            throw new IllegalArgumentException("Error: Connection URL is invalid.");
        }

        // 2. Perform resource intensive actions (simulated)
        System.out.println("   -> Loading driver for: " + connectionUrl);

        // Simulate database driver load success
        this.driverLoaded = true;

        System.out.println("   -> Driver loaded successfully.");

        System.out.println("[3. Custom Initialization] Bean is ready!");
    }

    public boolean isDriverLoaded() {
        return driverLoaded;
    }
}
