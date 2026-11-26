package com.ptit.hocphi.filter;

import com.ptit.hocphi.model.User;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;

@WebFilter(filterName = "AuthFilter", urlPatterns = {"/*"})
public class AuthFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {}

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest req = (HttpServletRequest) servletRequest;
        HttpServletResponse res = (HttpServletResponse) servletResponse;

        req.setCharacterEncoding("UTF-8");
        res.setCharacterEncoding("UTF-8");

        String path = req.getRequestURI();
        String contextPath = req.getContextPath();
        String relPath = path.substring(contextPath.length());

        // Allow static assets
        if (relPath.startsWith("/assets/") || relPath.startsWith("/common/") ||
                relPath.startsWith("/storage/bills/") ||
                relPath.endsWith(".css") || relPath.endsWith(".js") || relPath.endsWith(".png") ||
                relPath.endsWith(".jpg") || relPath.endsWith(".jpeg") || relPath.endsWith(".webp") ||
                relPath.endsWith(".gif") || relPath.endsWith(".svg") ||
                relPath.endsWith(".ico") || relPath.endsWith(".woff2")) {
            chain.doFilter(req, res);
            return;
        }

        // Allow public pages & APIs
        if (relPath.equals("/") || relPath.equals("/index.jsp") || relPath.equals("/login.jsp") ||
                relPath.equals("/api/auth/login") || relPath.equals("/api/auth/logout") || relPath.equals("/logout")) {

            // Special: Logout route
            if (relPath.equals("/logout")) {
                HttpSession session = req.getSession(false);
                if (session != null) session.invalidate();
                res.sendRedirect(contextPath + "/login.jsp");
                return;
            }

            // If already logged in and visiting login.jsp, redirect to user's home
            if (relPath.equals("/login.jsp")) {
                HttpSession session = req.getSession(false);
                User user = (session != null) ? (User) session.getAttribute("currentUser") : null;
                if (user != null) {
                    res.sendRedirect(contextPath + "/" + getHomeByRole(user.getRoleKey()));
                    return;
                }
            }

            chain.doFilter(req, res);
            return;
        }

        // Check authentication for protected pages and APIs
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            if (relPath.startsWith("/api/")) {
                res.setContentType("application/json;charset=UTF-8");
                res.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
                res.getWriter().print("{\"success\":false,\"message\":\"Chưa đăng nhập hệ thống\"}");
                return;
            }
            String file = relPath.startsWith("/") ? relPath.substring(1) : relPath;
            res.sendRedirect(contextPath + "/login.jsp?next=" + java.net.URLEncoder.encode(file, "UTF-8"));
            return;
        }

        // Role verification
        String role = user.getRoleKey(); // "admin", "staff", "student"

        // Profile feature removed: redirect directly to home
        if (relPath.equals("/profile.jsp")) {
            res.sendRedirect(contextPath + "/" + getHomeByRole(role));
            return;
        }
        if (relPath.startsWith("/api/profile")) {
            res.sendError(HttpServletResponse.SC_NOT_FOUND);
            return;
        }

        // Admin-only pages & APIs
        if (relPath.equals("/accounts.jsp") || relPath.startsWith("/api/admin/")) {
            if (!"admin".equals(role)) {
                denyAccess(req, res, role);
                return;
            }
        }

        // Staff-only pages & APIs
        if (relPath.equals("/support-staff.jsp") || relPath.startsWith("/api/support/staff") || relPath.startsWith("/api/support/reply")) {
            if (!"staff".equals(role) && !"admin".equals(role)) {
                denyAccess(req, res, role);
                return;
            }
        }

        // Student-only pages
        if (relPath.equals("/fees.jsp") || relPath.equals("/dashboard.jsp") ||
                relPath.equals("/choose-payment.jsp") || relPath.equals("/payment-gateway.jsp") ||
                relPath.equals("/history.jsp") || relPath.equals("/receipt.jsp") ||
                relPath.equals("/support-student.jsp") || relPath.startsWith("/api/fees") ||
                relPath.startsWith("/api/payment/") || relPath.equals("/api/support/supplement")) {

            if (relPath.equals("/dashboard.jsp")) {
                res.sendRedirect(contextPath + "/fees.jsp");
                return;
            }

            if (!"student".equals(role)) {
                denyAccess(req, res, role);
                return;
            }
        }

        chain.doFilter(req, res);
    }

    private void denyAccess(HttpServletRequest req, HttpServletResponse res, String role) throws IOException {
        String relPath = req.getRequestURI().substring(req.getContextPath().length());
        if (relPath.startsWith("/api/")) {
            res.setContentType("application/json;charset=UTF-8");
            res.setStatus(HttpServletResponse.SC_FORBIDDEN);
            res.getWriter().print("{\"success\":false,\"message\":\"Không có quyền truy cập chức năng này\"}");
            return;
        }
        res.sendRedirect(req.getContextPath() + "/" + getHomeByRole(role));
    }

    private String getHomeByRole(String role) {
        if ("admin".equals(role)) return "accounts.jsp";
        if ("staff".equals(role)) return "support-staff.jsp";
        return "fees.jsp";
    }

    @Override
    public void destroy() {}
}

