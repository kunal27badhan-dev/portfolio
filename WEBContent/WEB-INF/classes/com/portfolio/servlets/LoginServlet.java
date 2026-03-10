package com.portfolio.servlets;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;

/*
 * LoginServlet
 * ─────────────
 * PRIMARY DEMO OF RequestDispatcher.forward()
 *
 * On valid login:
 *   1. Create HttpSession
 *   2. Set request attributes (travel with the same request object)
 *   3. dispatcher.forward("/DashboardServlet")
 *      → URL stays at /LoginServlet in the browser
 *      → DashboardServlet receives the SAME request with our attributes
 *
 * On invalid login:
 *   → sendRedirect("login.html?error=invalid")
 *   → URL changes — CONTRAST with forward()
 */
@WebServlet("/LoginServlet")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        String email    = req.getParameter("email");
        String password = req.getParameter("password");

        if (email == null || password == null) {
            res.sendRedirect("login.html?error=invalid");
            return;
        }

        String key  = email.trim().toLowerCase();
        String[] stored = RegisterServlet.users.get(key);

        // ── Authentication check ──────────────────────────────────
        if (stored == null || !stored[1].equals(password)) {
            /*
             * INVALID CREDENTIALS — use sendRedirect
             * Why? We have nothing to pass server-side.
             * The browser makes a new GET. URL changes visibly.
             */
            res.sendRedirect("login.html?error=invalid");
            return;
        }

        // ── VALID LOGIN ───────────────────────────────────────────
        String name = stored[0];

        // 1. Prevent session fixation — invalidate any old session first
        HttpSession old = req.getSession(false);
        if (old != null) old.invalidate();

        // 2. Create a fresh session
        HttpSession session = req.getSession(true);
        session.setAttribute("loggedIn",  true);
        session.setAttribute("userName",  name);
        session.setAttribute("userEmail", key);
        session.setMaxInactiveInterval(30 * 60); // 30 min

        // 3. Set REQUEST ATTRIBUTES — these travel with this request object
        //    DashboardServlet will read them via req.getAttribute()
        req.setAttribute("userName",       name);
        req.setAttribute("userEmail",      key);
        req.setAttribute("dispatchedFrom", "LoginServlet");
        req.setAttribute("forwardDemo",
            "forward() was used — URL stayed at /LoginServlet!");

        /*
         * 4. REQUESTDISPATCHER.FORWARD()
         *    ─────────────────────────────
         *    · Server-side transfer — no new browser request
         *    · Browser URL stays as /LoginServlet
         *    · req & res objects passed to DashboardServlet INTACT
         *    · Our setAttribute() data above arrives in DashboardServlet
         *    · DashboardServlet MUST NOT have been written to yet
         */
        RequestDispatcher dispatcher = req.getRequestDispatcher("/DashboardServlet");
        dispatcher.forward(req, res);

        // Nothing written after forward() — it would cause IllegalStateException
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        // Already logged in? Go to dashboard via redirect
        HttpSession session = req.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute("loggedIn"))) {
            res.sendRedirect("DashboardServlet");
        } else {
            res.sendRedirect("login.html");
        }
    }
}
