package com.bookstore.listener;

import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebListener;
import jakarta.servlet.http.*;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;

@WebListener
public class AppListener implements ServletContextListener, HttpSessionListener {
    private static final AtomicInteger activeUsers = new AtomicInteger(0);

    @Override
    public void contextInitialized(ServletContextEvent e) {
        List<Book> books = new ArrayList<>();
        books.add(new Book(1, "Head First Java", "Kathy Sierra", 650));
        books.add(new Book(2, "Effective Java", "Joshua Bloch", 720));
        books.add(new Book(3, "Clean Code", "Robert Martin", 590));

        ServletContext ctx = e.getServletContext();
        ctx.setAttribute("catalogue", books);
        ctx.setAttribute("activeUsers", 0);
        System.out.println("BookStore started: Catalogue loaded.");
    }

    @Override
    public void contextDestroyed(ServletContextEvent e) {
        System.out.println("BookStore stopped.");
    }

    @Override
    public void sessionCreated(HttpSessionEvent e) {
        int count = activeUsers.incrementAndGet();
        e.getSession().getServletContext().setAttribute("activeUsers", count);
    }

    @Override
    public void sessionDestroyed(HttpSessionEvent e) {
        int count = activeUsers.decrementAndGet();
        e.getSession().getServletContext().setAttribute("activeUsers", Math.max(0, count));
    }
}