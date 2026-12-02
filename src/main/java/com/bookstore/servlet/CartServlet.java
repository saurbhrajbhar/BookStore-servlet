package com.bookstore.servlet;

import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.*;

@WebServlet("/cart")
public class CartServlet extends HttpServlet {
    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        HttpSession session = req.getSession(false);
        Map<Integer, Integer> cart = (Map<Integer, Integer>) session.getAttribute("cart");
        List<Book> catalogue = (List<Book>) getServletContext().getAttribute("catalogue");

        String action = req.getParameter("action");
        if ("add".equals(action) || "remove".equals(action)) {
            int id;
            try {
                id = Integer.parseInt(req.getParameter("id"));
            } catch (NumberFormatException e) {
                resp.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Book ID");
                return;
            }

            Book target = findBook(catalogue, id);
            if (target == null) {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND, "Book not found");
                return;
            }

            if ("add".equals(action)) {
                cart.merge(id, 1, Integer::sum);
            } else {
                cart.remove(id);
            }

            resp.sendRedirect(resp.encodeRedirectURL("cart"));
            return;
        }

        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();
        out.println("<html><body>");
        req.getRequestDispatcher("/header").include(req, resp);

        out.println("<h3>Your Shopping Cart</h3>");
        if (cart.isEmpty()) {
            out.println("<p>Your cart is empty. <a href='" + resp.encodeURL("catalog") + "'>Browse books</a></p>");
        } else {
            out.println("<table border='1' cellpadding='8'>");
            out.println("<tr><th>Title</th><th>Price</th><th>Qty</th><th>Subtotal</th><th>Action</th></tr>");
            double total = 0;

            for (Map.Entry<Integer, Integer> entry : cart.entrySet()) {
                Book b = findBook(catalogue, entry.getKey());
                if (b != null) {
                    int qty = entry.getValue();
                    double sub = b.getPrice() * qty;
                    total += sub;
                    String remUrl = resp.encodeURL("cart?action=remove&id=" + b.getId());

                    out.println("<tr>");
                    out.println("<td>" + b.getTitle() + "</td>");
                    out.println("<td>Rs. " + b.getPrice() + "</td>");
                    out.println("<td>" + qty + "</td>");
                    out.println("<td>Rs. " + sub + "</td>");
                    out.println("<td><a href='" + remUrl + "'>Remove</a></td>");
                    out.println("</tr>");
                }
            }
            out.println("</table>");
            out.println("<h4>Total: Rs. " + total + "</h4>");
            out.println("<form action='" + resp.encodeURL("checkout") + "' method='post'>");
            out.println("<input type='submit' value='Proceed to Checkout'>");
            out.println("</form>");
        }
        out.println("</body></html>");
    }

    private Book findBook(List<Book> catalogue, int id) {
        for (Book b : catalogue) {
            if (b.getId() == id) return b;
        }
        return null;
    }
}