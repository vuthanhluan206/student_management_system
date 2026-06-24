package com.example.quanlysinhvien.config;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.util.Queue;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;

@Component
public class RateLimitFilter implements Filter {

    // Store the list of timestamps of requests by: IP + ":" + endpoint
    private final ConcurrentHashMap<String, Queue<Long>> requestHistory = new ConcurrentHashMap<>();

    // Limit for /login (POST): max 5 times in 1 minute
    private static final int LIMIT_LOGIN = 5;
    private static final long WINDOW_LOGIN = 60000; // 1 minute in ms

    // Limit for /forgot-password and /quenmk (POST): max 3 times in 10 minutes
    private static final int LIMIT_OTP = 3;
    private static final long WINDOW_OTP = 600000; // 10 minutes in ms

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        
        if (request instanceof HttpServletRequest httpRequest && response instanceof HttpServletResponse httpResponse) {
            String ip = getClientIP(httpRequest);
            String uri = httpRequest.getRequestURI();
            String method = httpRequest.getMethod();

            if ("POST".equalsIgnoreCase(method)) {
                if (uri.equals("/login")) {
                    if (isRateLimited(ip + ":login", LIMIT_LOGIN, WINDOW_LOGIN)) {
                        sendRateLimitError(httpRequest, httpResponse, "You have signed in incorrectly too many times. Please try again after 1 minute!");
                        return;
                    }
                } else if (uri.equals("/forgot-password") || uri.equals("/quenmk")) {
                    if (isRateLimited(ip + ":otp", LIMIT_OTP, WINDOW_OTP)) {
                        sendRateLimitError(httpRequest, httpResponse, "You have requested too many times (max 3 times/10 minutes). Please wait!");
                        return;
                    }
                }
            }
        }

        chain.doFilter(request, response);
    }

    private boolean isRateLimited(String key, int maxRequests, long windowMs) {
        long now = System.currentTimeMillis();
        Queue<Long> timestamps = requestHistory.computeIfAbsent(key, k -> new ConcurrentLinkedQueue<>());

        // Remove requests that are older than the time window
        while (!timestamps.isEmpty() && now - timestamps.peek() > windowMs) {
            timestamps.poll();
        }

        if (timestamps.size() >= maxRequests) {
            return true;
        }

        timestamps.add(now);
        return false;
    }

    private void sendRateLimitError(HttpServletRequest request, HttpServletResponse response, String message) throws IOException {
        response.setStatus(429); // Too Many Requests
        request.getSession().setAttribute("quenMKError", message);
        
        // If it is a request to login, redirect to login page with error
        if (request.getRequestURI().equals("/login")) {
            response.sendRedirect("/login?error=ratelimit");
        } else {
            response.sendRedirect("/login");
        }
    }

    private String getClientIP(HttpServletRequest request) {
        String xfHeader = request.getHeader("X-Forwarded-For");
        if (xfHeader == null) {
            return request.getRemoteAddr();
        }
        return xfHeader.split(",")[0];
    }

    @Override
    public void destroy() {
    }
}
