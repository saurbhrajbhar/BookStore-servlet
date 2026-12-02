package com.bookstore.servlet;

import com.bookstore.model.Book;
import jakarta.servlet.*;
import jakarta.servlet.annotation.*;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.List;

@WebServlet(
    urlPatterns = "/catalog",
    initParams = @WebInitParam(name = "currency", value = "Rs."),
    loadOnStartup = 1
)
public class CatalogServlet extends HttpServlet {
    private String currency;

    @Override
    public void init() throws ServletException {
        currency = getServletConfig().getInitParameter("currency");
        System.out.println("CatalogServlet initialized with currency: " + currency);
    }

    @SuppressWarnings("unchecked")
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        out.println("<html><body>");
        req.getRequestDispatcher("/header").include(req, resp);

        out.println("<h3>Book Catalogue</h3>");
        out.println("<table border='1' cellpadding='8'>");
        out.println("<tr><th>ID</th><th>Title</th><th>Author</th><th>Price</th><th>Action</th></tr>");

        List<Book> books = (List<Book>) getServletContext().getAttribute("catalogue");
        for (Book b : books) {
            String addUrl = resp.encodeURL("cart?action=add&id=" + b.getId());
            out.println("<tr>");
            out.println("<td>" + b.getId() + "</td>");
            out.println("<td>" + b.getTitle() + "</td>");
            out.println("<td>" + b.getAuthor() + "</td>");
            out.println("<td>" + currency + " " + b.getPrice() + "</td>");
            out.println("<td><a href='" + addUrl + "'>Add to Cart</a></td>");
            out.println("</tr>");
        }

        out.println("</table></body></html>");
    }

    @Override
    public void destroy() {
        System.out.println("CatalogServlet destroyed.");
    }
}