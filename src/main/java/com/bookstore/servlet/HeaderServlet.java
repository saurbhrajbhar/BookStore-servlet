package com.bookstore.servlet;

import jakarta.servlet.*;
import jakarta.servlet.http.*;
import java.io.*;

public class HeaderServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        PrintWriter out = resp.getWriter();
        ServletContext ctx = getServletContext();

        String storeName = ctx.getInitParameter("storeName");
        String tagline = getServletConfig().getInitParameter("tagline");
        Integer activeUsers = (Integer) ctx.getAttribute("activeUsers");

        HttpSession session = req.getSession(false);
        String user = (session != null) ? (String) session.getAttribute("user") : "Guest";

        Integer visits = 1;
        if (session != null) {
            visits = (Integer) session.getAttribute("visits");
            visits = (visits == null) ? 1 : visits + 1;
            session.setAttribute("visits", visits);
        }

        out.println("<div style='background:#f4f4f4; padding:10px; border-bottom:1px solid #ccc;'>");
        out.println("<h2>" + storeName + " <small>(" + tagline + ")</small></h2>");
        out.println("<p>User: <b>" + user + "</b> | Active Users: <b>" + activeUsers + "</b> | Your Visits: <b>" + visits + "</b></p>");
        out.println("<nav>");
        out.println("<a href='" + resp.encodeURL("catalog") + "'>Catalogue</a> | ");
        out.println("<a href='" + resp.encodeURL("cart") + "'>View Cart</a> | ");
        out.println("<a href='" + resp.encodeURL("logout") + "'>Logout</a>");
        out.println("</nav></div><hr>");
    }
}