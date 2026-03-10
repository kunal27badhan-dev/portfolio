package com.portfolio.servlets;

import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

/*
 * DashboardServlet
 * ─────────────────
 * Demonstrates TWO dispatcher concepts:
 *
 * 1. RECEIVES a forward() from LoginServlet
 *    → Reads req.getAttribute("userName") etc.
 *    → URL in browser still shows /LoginServlet
 *
 * 2. CALLS include() on HeaderServlet
 *    → HeaderServlet writes navbar HTML into this response
 *    → Control returns here after include() completes
 *    → This servlet finishes writing the rest of the page
 *
 * Also demonstrates:
 *    → Session GUARD: if no valid session → sendRedirect to login
 */
@WebServlet("/DashboardServlet")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        handle(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        handle(req, res);
    }

    private void handle(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {

        // ── SESSION GUARD ─────────────────────────────────────────
        // If accessed directly without a valid session → redirect to login
        // This uses sendRedirect (contrast with how we ARRIVED via forward)
        HttpSession session = req.getSession(false);
        boolean hasSession = session != null && Boolean.TRUE.equals(session.getAttribute("loggedIn"));

        if (!hasSession) {
            res.sendRedirect("login.html?error=session");
            return;
        }

        // ── READ ATTRIBUTES ───────────────────────────────────────
        // These were set by LoginServlet before calling forward()
        // They arrive in THIS request object — same request, same data
        String userName       = (String) req.getAttribute("userName");
        String userEmail      = (String) req.getAttribute("userEmail");
        String dispatchedFrom = (String) req.getAttribute("dispatchedFrom");
        String forwardDemo    = (String) req.getAttribute("forwardDemo");

        // Fallback to session values if accessed directly (bookmarked URL)
        boolean wasForwarded = (dispatchedFrom != null);
        if (userName  == null) userName  = (String) session.getAttribute("userName");
        if (userEmail == null) userEmail = (String) session.getAttribute("userEmail");
        if (userName  == null) userName  = "User";
        if (userEmail == null) userEmail = "";

        String initial    = String.valueOf(userName.charAt(0)).toUpperCase();
        String ctx        = req.getContextPath();
        String loginTime  = LocalTime.now().format(DateTimeFormatter.ofPattern("hh:mm a"));

        // ── SET RESPONSE ──────────────────────────────────────────
        res.setContentType("text/html;charset=UTF-8");
        res.setHeader("Cache-Control","no-store");

        PrintWriter out = res.getWriter();

        // ══════════════════════════════════════════════════════════
        // BEGIN PAGE
        // ══════════════════════════════════════════════════════════
        out.println("<!DOCTYPE html>");
        out.println("<html lang='en'><head>");
        out.println("<meta charset='UTF-8'/><meta name='viewport' content='width=device-width,initial-scale=1.0'/>");
        out.println("<title>Dashboard — " + esc(userName) + "</title>");
        out.println("<link rel='preconnect' href='https://fonts.googleapis.com'>");
        out.println("<link href='https://fonts.googleapis.com/css2?family=Playfair+Display:wght@400;700;900&family=DM+Sans:wght@300;400;500;600&display=swap' rel='stylesheet'>");
        out.println("<script src='https://cdn.tailwindcss.com'></script>");
        out.println("<link rel='stylesheet' href='https://cdnjs.cloudflare.com/ajax/libs/font-awesome/6.5.0/css/all.min.css'/>");
        out.println("<link rel='stylesheet' href='" + ctx + "/css/style.css'/>");
        out.println("<script>tailwind.config={theme:{extend:{fontFamily:{display:['\"Playfair Display\"','serif'],body:['\"DM Sans\"','sans-serif']}}}}</script>");
        out.println("</head>");
        out.println("<body class='font-body dash-page'>");

        // Background
        out.println("<div class='dashboard-bg absolute inset-0'></div>");
        out.println("<div class='absolute inset-0' style='background:linear-gradient(135deg,rgba(26,37,23,.96),rgba(31,58,52,.88))'></div>");
        out.println("<div class='orb orb-1' style='opacity:.25'></div>");
        out.println("<div class='orb orb-2' style='opacity:.2'></div>");

        // ── INCLUDE() CALL ────────────────────────────────────────
        // DashboardServlet pauses here, HeaderServlet takes the pen,
        // writes its navbar HTML to this same response, then returns.
        RequestDispatcher headerDispatcher = req.getRequestDispatcher("/HeaderServlet");
        headerDispatcher.include(req, res);
        // Control is back here now. HeaderServlet has written the navbar.
        // We continue writing the rest of the page below.
        // ─────────────────────────────────────────────────────────

        out.println("<main class='dash-main'>");

        // ── WELCOME BANNER ────────────────────────────────────────
        out.println("<div class='glass-dark rounded-3xl p-8 mb-6 auth-enter'>");
        out.println("  <div style='display:flex;flex-wrap:wrap;align-items:center;gap:24px;'>");
        out.println("    <div style='width:80px;height:80px;border-radius:20px;background:linear-gradient(135deg,#ACC8A2,#1F3A34);display:flex;align-items:center;justify-content:center;font-family:\"Playfair Display\",serif;font-size:2rem;font-weight:900;color:#fff;flex-shrink:0;box-shadow:0 8px 32px rgba(0,0,0,.3);'>" + esc(initial) + "</div>");
        out.println("    <div>");
        out.println("      <p style='color:rgba(255,255,255,.5);font-size:.7rem;font-weight:700;letter-spacing:3px;text-transform:uppercase;margin-bottom:4px;'>Welcome back,</p>");
        out.println("      <h1 style='font-family:\"Playfair Display\",serif;font-size:2rem;font-weight:900;color:#fff;margin-bottom:4px;'>" + esc(userName) + "</h1>");
        out.println("      <p style='color:rgba(255,255,255,.45);font-size:.85rem;'>" + esc(userEmail) + "</p>");
        out.println("      <div style='display:flex;align-items:center;gap:8px;margin-top:10px;'>");
        out.println("        <span style='width:8px;height:8px;border-radius:50%;background:#22c55e;display:inline-block;animation:pulse 2s ease-in-out infinite;'></span>");
        out.println("        <span style='color:#22c55e;font-size:.75rem;font-weight:600;'>Session Active · HttpSession</span>");
        out.println("      </div>");
        out.println("    </div>");
        out.println("    <div style='margin-left:auto;text-align:center;'>");
        out.println("      <p style='font-family:\"Playfair Display\",serif;font-size:1.6rem;font-weight:900;color:#fff;'>" + esc(loginTime) + "</p>");
        out.println("      <p style='color:rgba(255,255,255,.35);font-size:.72rem;'>Login Time</p>");
        out.println("    </div>");
        out.println("  </div>");
        out.println("</div>");

        // ── REQUESTDISPATCHER ACTIVITY LOG ────────────────────────
        out.println("<div class='activity-log mb-6 auth-enter' style='animation-delay:.1s'>");
        out.println("  <div style='display:flex;align-items:center;gap:10px;margin-bottom:20px;'>");
        out.println("    <div style='width:36px;height:36px;border-radius:10px;background:rgba(172,200,162,.15);display:flex;align-items:center;justify-content:center;'>");
        out.println("      <i class='fa fa-diagram-project' style='color:#ACC8A2'></i>");
        out.println("    </div>");
        out.println("    <h3 style='font-family:\"Playfair Display\",serif;font-size:1.1rem;font-weight:700;color:#fff;'>RequestDispatcher — Live Activity Log</h3>");
        out.println("  </div>");

        // Step 1: forward
        out.println("  <div class='activity-step'>");
        out.println("    <div class='step-num' style='background:rgba(34,197,94,.2);color:#22c55e;'>1</div>");
        out.println("    <div style='flex:1;'>");
        out.println("      <p style='color:#fff;font-weight:600;font-size:.9rem;margin-bottom:6px;'><span style='color:#22c55e'>✓ forward()</span> — LoginServlet → DashboardServlet</p>");
        out.println("      <p style='color:rgba(255,255,255,.55);font-size:.8rem;font-family:\"Courier New\",monospace;margin-bottom:6px;'>dispatcher.forward(\"/DashboardServlet\")</p>");
        if (wasForwarded) {
            out.println("      <div style='background:rgba(34,197,94,.08);border:1px solid rgba(34,197,94,.2);border-radius:10px;padding:10px 14px;font-size:.78rem;'>");
            out.println("        <p style='color:rgba(255,255,255,.7);margin-bottom:4px;'>Attributes received in this request object:</p>");
            out.println("        <p style='font-family:\"Courier New\",monospace;color:#86efac;'>userName = \"" + esc(userName) + "\"</p>");
            out.println("        <p style='font-family:\"Courier New\",monospace;color:#86efac;'>userEmail = \"" + esc(userEmail) + "\"</p>");
            out.println("        <p style='font-family:\"Courier New\",monospace;color:#86efac;'>dispatchedFrom = \"" + esc(dispatchedFrom) + "\"</p>");
            out.println("        <p style='color:#fbbf24;margin-top:6px;font-size:.75rem;'>⚠ Check your browser URL bar — it still shows <strong>/LoginServlet</strong></p>");
            out.println("      </div>");
        } else {
            out.println("      <div style='background:rgba(251,191,36,.08);border:1px solid rgba(251,191,36,.2);border-radius:10px;padding:10px 14px;font-size:.78rem;'>");
            out.println("        <p style='color:#fbbf24;'>ℹ Page accessed directly via session (no forward this time). Login again to see the forward() live.</p>");
            out.println("      </div>");
        }
        out.println("    </div>");
        out.println("  </div>");

        // Step 2: include
        out.println("  <div class='activity-step'>");
        out.println("    <div class='step-num' style='background:rgba(59,130,246,.2);color:#60a5fa;'>2</div>");
        out.println("    <div style='flex:1;'>");
        out.println("      <p style='color:#fff;font-weight:600;font-size:.9rem;margin-bottom:6px;'><span style='color:#60a5fa'>✓ include()</span> — DashboardServlet → HeaderServlet</p>");
        out.println("      <p style='color:rgba(255,255,255,.55);font-size:.8rem;font-family:\"Courier New\",monospace;margin-bottom:6px;'>dispatcher.include(\"/HeaderServlet\")</p>");
        out.println("      <div style='background:rgba(59,130,246,.08);border:1px solid rgba(59,130,246,.2);border-radius:10px;padding:10px 14px;font-size:.78rem;'>");
        out.println("        <p style='color:rgba(255,255,255,.7);margin-bottom:4px;'>What happened during include():</p>");
        out.println("        <p style='color:#93c5fd;font-family:\"Courier New\",monospace;'>→ DashboardServlet called include()</p>");
        out.println("        <p style='color:#93c5fd;font-family:\"Courier New\",monospace;'>→ HeaderServlet wrote navbar HTML to response</p>");
        out.println("        <p style='color:#93c5fd;font-family:\"Courier New\",monospace;'>→ Control returned to DashboardServlet</p>");
        out.println("        <p style='color:#93c5fd;font-family:\"Courier New\",monospace;'>→ DashboardServlet continued writing page</p>");
        out.println("        <p style='color:#fbbf24;margin-top:6px;font-size:.75rem;'>👆 The navbar above this panel was written by HeaderServlet!</p>");
        out.println("      </div>");
        out.println("    </div>");
        out.println("  </div>");

        // Step 3: sendRedirect mention
        out.println("  <div class='activity-step'>");
        out.println("    <div class='step-num' style='background:rgba(249,115,22,.2);color:#fb923c;'>3</div>");
        out.println("    <div style='flex:1;'>");
        out.println("      <p style='color:#fff;font-weight:600;font-size:.9rem;margin-bottom:6px;'><span style='color:#fb923c'>sendRedirect()</span> — Used for logout &amp; guard</p>");
        out.println("      <p style='color:rgba(255,255,255,.55);font-size:.8rem;font-family:\"Courier New\",monospace;margin-bottom:6px;'>res.sendRedirect(\"login.html?logout=true\")</p>");
        out.println("      <div style='background:rgba(249,115,22,.08);border:1px solid rgba(249,115,22,.2);border-radius:10px;padding:10px 14px;font-size:.78rem;color:rgba(255,255,255,.6);'>");
        out.println("        Click Logout → LogoutServlet.invalidate() → sendRedirect → URL changes to login.html");
        out.println("      </div>");
        out.println("    </div>");
        out.println("  </div>");

        out.println("</div>"); // end activity-log

        // ── METHOD COMPARISON TABLE ───────────────────────────────
        out.println("<div class='glass-dark rounded-3xl p-6 mb-6 auth-enter' style='animation-delay:.2s'>");
        out.println("  <h3 style='font-family:\"Playfair Display\",serif;font-weight:700;font-size:1rem;color:#fff;margin-bottom:16px;'>Dispatcher Method Comparison</h3>");
        out.println("  <div style='overflow-x:auto;'>");
        out.println("  <table class='method-table'>");
        out.println("    <thead><tr>");
        out.println("      <th>Method</th><th>URL Changes?</th><th>Data Passing</th><th>After Call</th><th>Used In This App</th>");
        out.println("    </tr></thead>");
        out.println("    <tbody>");
        out.println("      <tr class='highlight-row'><td><span class='code-pill'>forward()</span></td><td class='no-badge'>❌ No</td><td>req.setAttribute()</td><td>Caller stops</td><td>Login ✓ → Dashboard</td></tr>");
        out.println("      <tr class='highlight-row'><td><span class='code-pill'>include()</span></td><td class='no-badge'>❌ No</td><td>req.setAttribute()</td><td>Caller continues</td><td>Dashboard → Header</td></tr>");
        out.println("      <tr><td><span class='code-pill'>sendRedirect()</span></td><td class='yes-badge'>✅ Yes</td><td>URL params only</td><td>Browser re-requests</td><td>Register, Logout, Guard</td></tr>");
        out.println("    </tbody>");
        out.println("  </table>");
        out.println("  </div>");
        out.println("</div>");

        // ── INFO CARDS GRID ───────────────────────────────────────
        out.println("<div style='display:grid;grid-template-columns:repeat(auto-fit,minmax(260px,1fr));gap:20px;margin-bottom:24px;'>");

        // Session card
        out.println("<div class='glass-dark rounded-2xl p-6 auth-enter' style='animation-delay:.3s'>");
        out.println("  <div style='display:flex;align-items:center;gap:10px;margin-bottom:16px;'>");
        out.println("    <div style='width:36px;height:36px;border-radius:10px;background:rgba(172,200,162,.15);display:flex;align-items:center;justify-content:center;'><i class='fa fa-shield-halved' style='color:#ACC8A2'></i></div>");
        out.println("    <h3 style='font-family:\"Playfair Display\",serif;font-weight:700;color:#fff;'>Session Info</h3>");
        out.println("  </div>");
        String sid = req.getSession(false) != null ? req.getSession(false).getId().substring(0,12)+"..." : "n/a";
        out.println("  <div style='space-y:8px;font-size:.82rem;'>");
        out.println("    <div style='display:flex;justify-content:space-between;padding:7px 0;border-bottom:1px solid rgba(255,255,255,.07);'><span style='color:rgba(255,255,255,.45);'>Status</span><span style='color:#22c55e;font-weight:600;'>✓ Authenticated</span></div>");
        out.println("    <div style='display:flex;justify-content:space-between;padding:7px 0;border-bottom:1px solid rgba(255,255,255,.07);'><span style='color:rgba(255,255,255,.45);'>Session ID</span><span style='color:rgba(255,255,255,.7);font-family:monospace;font-size:.72rem;'>" + esc(sid) + "</span></div>");
        out.println("    <div style='display:flex;justify-content:space-between;padding:7px 0;border-bottom:1px solid rgba(255,255,255,.07);'><span style='color:rgba(255,255,255,.45);'>Timeout</span><span style='color:rgba(255,255,255,.7);'>30 minutes</span></div>");
        out.println("    <div style='display:flex;justify-content:space-between;padding:7px 0;'><span style='color:rgba(255,255,255,.45);'>Cookie</span><span style='color:rgba(255,255,255,.7);font-family:monospace;font-size:.72rem;'>JSESSIONID</span></div>");
        out.println("  </div>");
        out.println("</div>");

        // Stack card
        out.println("<div class='glass-dark rounded-2xl p-6 auth-enter' style='animation-delay:.4s'>");
        out.println("  <div style='display:flex;align-items:center;gap:10px;margin-bottom:16px;'>");
        out.println("    <div style='width:36px;height:36px;border-radius:10px;background:rgba(172,200,162,.15);display:flex;align-items:center;justify-content:center;'><i class='fa fa-layer-group' style='color:#ACC8A2'></i></div>");
        out.println("    <h3 style='font-family:\"Playfair Display\",serif;font-weight:700;color:#fff;'>Stack</h3>");
        out.println("  </div>");
        String[][] stack = {{"fab fa-java","text-orange-400","Java 11+ / Jakarta Servlet API"},{"fa fa-server","text-green-400","Apache Tomcat 10.x"},{"fab fa-html5","text-orange-500","HTML5 (no JSP)"},{"fa fa-palette","text-blue-400","Tailwind CSS CDN"},{"fa fa-lock","text-yellow-400","In-Memory ConcurrentHashMap"}};
        for (String[] s : stack) {
            out.println("<div style='display:flex;align-items:center;gap:10px;padding:5px 0;'>");
            out.println("  <i class='" + s[0] + " " + s[1] + "' style='width:16px;'></i>");
            out.println("  <span style='color:rgba(255,255,255,.65);font-size:.82rem;'>" + s[2] + "</span>");
            out.println("</div>");
        }
        out.println("</div>");

        out.println("</div>"); // end grid

        // ── QUICK ACTIONS ─────────────────────────────────────────
        out.println("<div class='glass-dark rounded-2xl p-6 auth-enter' style='animation-delay:.5s'>");
        out.println("  <h3 style='font-family:\"Playfair Display\",serif;font-weight:700;color:#fff;margin-bottom:14px;'>Quick Actions</h3>");
        out.println("  <div style='display:flex;flex-wrap:wrap;gap:12px;'>");
        out.println("    <a href='" + ctx + "/index.html' class='btn-solid' style='padding:10px 20px;border-radius:12px;font-size:.82rem;font-weight:600;text-decoration:none;'><i class='fa fa-house' style='margin-right:6px;'></i>Portfolio</a>");
        out.println("    <a href='" + ctx + "/index.html#projects' class='glass' style='padding:10px 20px;border-radius:12px;font-size:.82rem;font-weight:600;color:rgba(255,255,255,.75);text-decoration:none;border:1px solid rgba(255,255,255,.12);'><i class='fa fa-code-branch' style='margin-right:6px;'></i>Projects</a>");
        out.println("    <a href='" + ctx + "/LogoutServlet' class='btn-danger' style='padding:10px 20px;border-radius:12px;font-size:.82rem;font-weight:600;text-decoration:none;'><i class='fa fa-right-from-bracket' style='margin-right:6px;'></i>Logout</a>");
        out.println("  </div>");
        out.println("</div>");

        out.println("</main>"); // end dash-main
        out.println("</body></html>");
    }

    /** Escape HTML to prevent XSS */
    private String esc(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;").replace("'","&#x27;");
    }
}
