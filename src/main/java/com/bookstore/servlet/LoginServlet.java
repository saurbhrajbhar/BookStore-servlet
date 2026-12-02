package com.bookstore.servlet;

import jakarta.servlet.*;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.*;
import java.io.*;
import java.util.LinkedHashMap;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        resp.setContentType("text/html");
        PrintWriter out = resp.getWriter();

        String savedUser = "";
        Cookie[] cookies = req.getCookies();
        if (cookies != null) {
            for (Cookie c : cookies) {
                if ("savedUser".equals(c.getName())) {
                    savedUser = c.getValue();
                }
            }
        }

        String error = (String) req.getAttribute("error");

        out.println("<html><body><h2>BookStore Login</h2>");
        if (error != null) {
            out.println("<p style='color:red;'>" + error + "</p>");
        }
        out.println("<form action='login' method='post'>");
        out.println("Username: <input type='text' name='username' value='" + savedUser + "' required><br><br>");
        out.println("Password: <input type='password' name='password' required><br><br>");
        out.println("<input type='checkbox' name='remember' " + (savedUser.isEmpty() ? "" : "checked") + "> Remember my username<br><br>");
        out.println("<input type='submit' value='Login'>");
        out.println("</form>");
        out.println("<p><small>Hint: student / java123</small></p>");
        out.println("</body></html>");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {
        String user = req.getParameter("username");
        String pass = req.getParameter("password");

        if ("student".equals(user) && "java123".equals(pass)) {
            HttpSession session = req.getSession();
            req.changeSessionId();
            session.setAttribute("user", user);
            session.setAttribute("cart", new LinkedHashMap<Integer, Integer>());

            if (req.getParameter("remember") != null) {
                Cookie c = new Cookie("savedUser", user);
                c.setMaxAge(7 * 24 * 60 * 60);
                c.setHttpOnly(true);
                resp.addCookie(c);
            } else {
                Cookie del = new Cookie("savedUser", "");
                del.setMaxAge(0);
                resp.addCookie(del);
            }

            resp.sendRedirect(resp.encodeRedirectURL("catalog"));
        } else {
            req.setAttribute("error", "Invalid username or password");
            doGet(req, resp);
        }
    }
}