package com.jeff.ticketing.common.filter;

import com.jeff.ticketing.common.context.UserContext;
import jakarta.servlet.Filter;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;

public class UserContextFilter implements Filter {

    public static final String HEADER_USER_ID = "X-User-Id";
    public static final String HEADER_USERNAME = "X-Username";

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest httpRequest = (HttpServletRequest) request;
        try {
            String userIdStr = httpRequest.getHeader(HEADER_USER_ID);
            if (userIdStr != null && !userIdStr.isBlank()) {
                UserContext.setUserId(Long.parseLong(userIdStr));
            }
            String username = httpRequest.getHeader(HEADER_USERNAME);
            if (username != null && !username.isBlank()) {
                UserContext.setUsername(username);
            }
            chain.doFilter(request, response);
        } finally {
            UserContext.clear();
        }
    }
}
