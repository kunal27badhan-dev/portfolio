package com.portfolio.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/*
 * LogoutServlet
 * ─────────────
 * Demonstrates sendRedirect after session destruction.
 *
 * Why sendRedirect (not forward)?
 *   → Session is gone — nothing to pass via request attributes
 *   → We want the URL to change to login.html (clean browser history)
 *   → User can bookmark/refresh login without resubmitting a form
 */
@WebServlet("/LogoutServlet")
public class LogoutServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);
        if (session != null) {
            session.invalidate(); // destroy all session data
        }

        // sendRedirect → browser makes a fresh GET to login.html
        // URL changes from /LogoutServlet to /login.html?logout=true
        res.sendRedirect("login.html?logout=true");
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        doGet(req, res);
    }
}
