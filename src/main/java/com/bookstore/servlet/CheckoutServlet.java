package com.bookstore.servlet;

import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/checkout")
public class CheckoutServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.sendRedirect(resp.encodeRedirectURL("cart"));
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        List<Book> catalogue = (List<Book>) getServletContext().getAttribute("catalogue");

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<html><body>");
        req.getRequestDispatcher("/header").include(req, resp);

        out.println("<h3>Order Confirmation</h3>");
        if (cart == null || cart.isEmpty()) {
            out.println("<p>No items to check out.</p>");
        } else {
            double total = 0;
            out.println("<ul>");
            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                for (Book b : catalogue) {
                    if (b.getId() == entry.getKey()) {
                        double sub = b.getPrice() * entry.getValue();
                        total += sub;
                        out.println("<li>" + b.getTitle() + " x " + entry.getValue() + " = Rs. " + sub + "</li>");
                    }
                }
            }
            out.println("</ul>");
            out.println("<h4>Amount Paid: Rs. " + total + "</h4>");
            out.println("<p>Thank you for your order!</p>");

            cart.clear();
        }
        out.println("<a href='" + resp.encodeURL("catalog") + "'>Continue Shopping</a>");
        out.println("</body></html>");
    }
}