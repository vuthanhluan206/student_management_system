package com.example.quanlysinhvien.controller;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

@ControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger logger = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(Exception.class)
    public String handleException(Exception ex, Model model) {
        logger.error("Unexpected system error: ", ex);
        model.addAttribute("errorMessage", ex.getMessage() != null ? ex.getMessage() : "Có lỗi hệ thống xảy ra!");
        model.addAttribute("errorDetail", ex.getClass().getName());
        return "error";
    }

    @ExceptionHandler(RuntimeException.class)
    public String handleRuntimeException(RuntimeException ex, Model model) {
        logger.error("Runtime error: ", ex);
        model.addAttribute("errorMessage", ex.getMessage());
        model.addAttribute("errorDetail", "RuntimeException: " + ex.getClass().getSimpleName());
        return "error";
    }
}
