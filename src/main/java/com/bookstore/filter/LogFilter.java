package com.bookstore.filter;

import jakarta.servlet.*;
import jakarta.servlet.http.HttpServletRequest;
import java.io.IOException;

public class LogFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse resp, FilterChain chain)
            throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) req;
        long start = System.currentTimeMillis();
        System.out.println("[LOG] " + request.getMethod() + " " + request.getRequestURI());

        chain.doFilter(req, resp);

        long elapsed = System.currentTimeMillis() - start;
        System.out.println("[LOG] Completed in " + elapsed + " ms");
    }
}