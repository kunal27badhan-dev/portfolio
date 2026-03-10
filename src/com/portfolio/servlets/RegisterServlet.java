package com.portfolio.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.util.concurrent.ConcurrentHashMap;

/*
 * RegisterServlet
 * ───────────────
 * Owns the shared in-memory user store.
 * LoginServlet reads RegisterServlet.users directly (same JVM, static field).
 *
 * Navigation used: ONLY sendRedirect()
 *   → on success : sendRedirect("login.html?registered=true")
 *   → on error   : sendRedirect("register.html?error=...")
 *
 * No forward() used here — this shows the CONTRAST with LoginServlet.
 */
@WebServlet("/RegisterServlet")
public class RegisterServlet extends HttpServlet {

    /*
     * SHARED USER STORE
     * key   = email (lowercase)
     * value = String[]{ name, password }
     *
     * Accessed by LoginServlet via RegisterServlet.users
     */
    static final ConcurrentHashMap<String, String[]> users = new ConcurrentHashMap<>();

    static {
        // Pre-seeded demo account
        users.put("demo@test.com", new String[]{ "Kunal Badhan", "demo123" });
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String name     = req.getParameter("name");
        String email    = req.getParameter("email");
        String password = req.getParameter("password");
        String confirm  = req.getParameter("confirmPassword");

        // ── Validate ──────────────────────────────────────────────
        if (name == null || name.trim().isEmpty()
                || email == null || email.trim().isEmpty()
                || password == null || password.isEmpty()) {
            res.sendRedirect("register.html?error=empty");
            return;
        }

        if (password.length() < 6) {
            res.sendRedirect("register.html?error=weak");
            return;
        }

        if (!password.equals(confirm)) {
            res.sendRedirect("register.html?error=mismatch");
            return;
        }

        String key = email.trim().toLowerCase();

        if (users.containsKey(key)) {
            // ── Email already exists → sendRedirect (URL changes) ──
            res.sendRedirect("register.html?error=exists");
            return;
        }

        // ── Register ──────────────────────────────────────────────
        users.put(key, new String[]{ name.trim(), password });

        // sendRedirect → browser makes fresh GET to login.html
        // request attributes would be lost here anyway, so redirect is correct
        res.sendRedirect("login.html?registered=true");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        res.sendRedirect("register.html");
    }
}
