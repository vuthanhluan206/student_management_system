package com.example.quanlysinhvien.bean.lifecycle;

import org.springframework.context.annotation.Bean;

public class AppConfig {

    @Bean(initMethod = "customInitMethod") // Specify the init method name
    public DatabaseConnector databaseConnector() {
        DatabaseConnector connector = new DatabaseConnector();
        // Perform DI for property (Setter Injection)
        connector.setConnectionUrl("jdbc:postgresql://localhost:5432/mydb");
        return connector;
    }
}
