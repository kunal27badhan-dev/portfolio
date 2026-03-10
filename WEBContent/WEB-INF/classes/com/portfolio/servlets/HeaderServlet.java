package com.portfolio.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.PrintWriter;

/*
 * HeaderServlet
 * ─────────────
 * DEMO OF RequestDispatcher.include()
 *
 * This servlet is NEVER called directly by the browser.
 * It is only ever invoked by DashboardServlet via:
 *
 *     RequestDispatcher d = req.getRequestDispatcher("/HeaderServlet");
 *     d.include(req, res);
 *
 * When include() is called:
 *   · This servlet writes its navbar HTML into the SHARED response stream
 *   · Control then RETURNS to DashboardServlet
 *   · DashboardServlet continues writing the rest of the page
 *
 * It reads userName from the request attribute set by LoginServlet.
 */
@WebServlet("/HeaderServlet")
public class HeaderServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        writeHeader(req, res);
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse res)
            throws ServletException, IOException {
        writeHeader(req, res);
    }

    private void writeHeader(HttpServletRequest req, HttpServletResponse res)
            throws IOException {

        // Read the userName attribute set by LoginServlet (travels via forward)
        String userName = (String) req.getAttribute("userName");
        if (userName == null) {
            // Fallback to session if accessed without a forward chain
            if (req.getSession(false) != null)
                userName = (String) req.getSession(false).getAttribute("userName");
        }
        if (userName == null) userName = "User";

        String initial = String.valueOf(userName.charAt(0)).toUpperCase();
        String ctx     = req.getContextPath(); // e.g. "/portfolio"

        /*
         * Write the navbar HTML directly to the response.
         * This output merges into whatever DashboardServlet has already written.
         * After this method returns, control goes back to DashboardServlet.
         */
        PrintWriter out = res.getWriter();

        out.println("<!-- ═══ HeaderServlet output (via include()) begins ═══ -->");
        out.println("<nav style='position:relative;z-index:50;border-bottom:1px solid rgba(255,255,255,.1);'>");
        out.println("  <div style='max-width:900px;margin:0 auto;padding:16px 24px;display:flex;align-items:center;justify-content:space-between;'>");

        // Logo
        out.println("    <a href='" + ctx + "/index.html' style='font-family:\"Playfair Display\",serif;font-weight:900;font-size:1.25rem;color:#fff;text-decoration:none;'>");
        out.println("      <span style='color:#ACC8A2'>K</span>B");
        out.println("    </a>");

        // Right side: include badge + user chip + logout
        out.println("    <div style='display:flex;align-items:center;gap:12px;'>");

        // "included via include()" badge
        out.println("      <span style='background:rgba(59,130,246,.2);border:1px solid rgba(59,130,246,.35);color:#93c5fd;font-size:.65rem;font-weight:700;letter-spacing:.5px;text-transform:uppercase;padding:3px 10px;border-radius:9999px;'>");
        out.println("        include() — HeaderServlet");
        out.println("      </span>");

        // User chip
        out.println("      <div style='background:rgba(255,255,255,.1);backdrop-filter:blur(12px);border:1px solid rgba(255,255,255,.15);padding:6px 14px;border-radius:9999px;display:flex;align-items:center;gap:8px;'>");
        out.println("        <div style='width:28px;height:28px;border-radius:50%;background:linear-gradient(135deg,#ACC8A2,#1F3A34);display:flex;align-items:center;justify-content:center;font-weight:700;font-size:.8rem;color:#fff;'>" + escHtml(initial) + "</div>");
        out.println("        <span style='color:#fff;font-size:.85rem;font-weight:500;'>" + escHtml(userName) + "</span>");
        out.println("      </div>");

        // Logout button
        out.println("      <a href='" + ctx + "/LogoutServlet' style='background:linear-gradient(135deg,#dc2626,#b91c1c);color:#fff;padding:8px 16px;border-radius:9999px;font-size:.8rem;font-weight:600;text-decoration:none;display:flex;align-items:center;gap:6px;'>");
        out.println("        <i class='fa fa-right-from-bracket'></i> Logout");
        out.println("      </a>");

        out.println("    </div>");
        out.println("  </div>");
        out.println("</nav>");
        out.println("<!-- ═══ HeaderServlet output ends — control returns to DashboardServlet ═══ -->");
    }

    private String escHtml(String s) {
        if (s == null) return "";
        return s.replace("&","&amp;").replace("<","&lt;").replace(">","&gt;").replace("\"","&quot;");
    }
}
