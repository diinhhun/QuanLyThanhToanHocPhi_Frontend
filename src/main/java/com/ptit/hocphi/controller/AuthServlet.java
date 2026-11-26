package com.ptit.hocphi.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ptit.hocphi.dao.UserDAO;
import com.ptit.hocphi.model.Student;
import com.ptit.hocphi.model.User;
import com.ptit.hocphi.util.JsonUtil;
import com.ptit.hocphi.util.PasswordUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "AuthServlet", urlPatterns = {"/api/auth/login", "/api/auth/logout", "/api/auth/current-user"})
public class AuthServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();
        if ("/api/auth/current-user".equals(path)) {
            HttpSession session = req.getSession(false);
            User user = (session != null) ? (User) session.getAttribute("currentUser") : null;
            if (user == null) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
                return;
            }
            JsonUtil.sendSuccess(resp, "OK", mapUserToFrontend(user));
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        if ("/api/auth/login".equals(path)) {
            handleLogin(req, resp);
        } else if ("/api/auth/logout".equals(path)) {
            HttpSession session = req.getSession(false);
            if (session != null) {
                session.invalidate();
            }
            JsonUtil.sendSuccess(resp, "Đã đăng xuất thành công", null);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleLogin(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String username = null;
        String password = null;

        // Support both form-urlencoded and JSON body
        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("username")) username = json.get("username").getAsString();
                if (json.has("password")) password = json.get("password").getAsString();
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            username = req.getParameter("username");
            password = req.getParameter("password");
        }

        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Vui lòng nhập tên đăng nhập và mật khẩu.");
            return;
        }

        User user = userDAO.findByUsername(username.trim());
        if (user == null || !PasswordUtil.checkPassword(password, user.getMatKhauHash())) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Tên đăng nhập hoặc mật khẩu không chính xác.");
            return;
        }

        if (!"HOAT_DONG".equalsIgnoreCase(user.getTrangThaiTaiKhoan())) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_FORBIDDEN, "Tài khoản của bạn đã bị khóa.");
            return;
        }

        // Set session
        HttpSession session = req.getSession(true);
        session.setAttribute("currentUser", user);

        Map<String, Object> data = mapUserToFrontend(user);
        String destination = "fees.jsp";
        if ("admin".equals(user.getRoleKey())) {
            destination = "accounts.jsp";
        } else if ("staff".equals(user.getRoleKey())) {
            destination = "support-staff.jsp";
        }
        data.put("redirectUrl", destination);

        JsonUtil.sendSuccess(resp, "Đăng nhập thành công", data);
    }

    public static Map<String, Object> mapUserToFrontend(User u) {
        Map<String, Object> m = new HashMap<>();
        m.put("id", u.getMaNguoiDung());
        m.put("username", u.getTenDangNhap());
        m.put("name", u.getHoTen());
        m.put("role", u.getRoleKey()); // "admin", "staff", "student"
        m.put("roleName", u.getVaiTro());
        m.put("status", "HOAT_DONG".equalsIgnoreCase(u.getTrangThaiTaiKhoan()) ? "active" : "locked");
        m.put("email", u.getEmail());
        m.put("phone", u.getSoDienThoai());

        if (u instanceof Student) {
            Student s = (Student) u;
            m.put("className", s.getMaLop());
            m.put("major", s.getNganhHoc());
            m.put("code", s.getMaNguoiDung());
        } else {
            m.put("code", u.getMaNguoiDung());
        }
        return m;
    }
}

