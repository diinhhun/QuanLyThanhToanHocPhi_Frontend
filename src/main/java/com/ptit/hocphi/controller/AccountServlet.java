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

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@WebServlet(name = "AccountServlet", urlPatterns = {
        "/api/admin/accounts",
        "/api/admin/account/save",
        "/api/admin/account/toggle-status"
})
public class AccountServlet extends HttpServlet {
    private final UserDAO userDAO = new UserDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();
        if ("/api/admin/accounts".equals(path)) {
            List<User> list = userDAO.findAll();
            List<Map<String, Object>> frontList = new ArrayList<>();
            for (User u : list) {
                frontList.add(AuthServlet.mapUserToFrontend(u));
            }
            JsonUtil.sendSuccess(resp, "OK", frontList);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();

        if ("/api/admin/account/save".equals(path)) {
            handleSaveAccount(req, resp);
        } else if ("/api/admin/account/toggle-status".equals(path)) {
            handleToggleStatus(req, resp);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleSaveAccount(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = null;
        String username = null;
        String name = null;
        String email = null;
        String phone = null;
        String role = null;
        String password = null;
        String className = null;
        String major = null;
        boolean isEdit = false;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("id")) id = json.get("id").getAsString();
                if (json.has("username")) username = json.get("username").getAsString();
                if (json.has("name")) name = json.get("name").getAsString();
                if (json.has("email")) email = json.get("email").getAsString();
                if (json.has("phone")) phone = json.get("phone").getAsString();
                if (json.has("role")) role = json.get("role").getAsString();
                if (json.has("password")) password = json.get("password").getAsString();
                if (json.has("className")) className = json.get("className").getAsString();
                if (json.has("major")) major = json.get("major").getAsString();
                if (json.has("isEdit")) isEdit = json.get("isEdit").getAsBoolean();
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            id = req.getParameter("id");
            username = req.getParameter("username");
            name = req.getParameter("name");
            email = req.getParameter("email");
            phone = req.getParameter("phone");
            role = req.getParameter("role");
            password = req.getParameter("password");
            className = req.getParameter("className");
            major = req.getParameter("major");
            isEdit = Boolean.parseBoolean(req.getParameter("isEdit"));
        }

        if (id == null || id.trim().isEmpty() || username == null || username.trim().isEmpty()
                || name == null || name.trim().isEmpty() || email == null || email.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Vui lòng nhập đầy đủ các trường bắt buộc.");
            return;
        }

        // Map role
        String dbRole = "BoPhanHoTro";
        if ("Admin".equalsIgnoreCase(role) || "ADMIN".equalsIgnoreCase(role)) {
            dbRole = "Admin";
        } else if ("SinhVien".equalsIgnoreCase(role) || "SINH_VIEN".equalsIgnoreCase(role) || "student".equalsIgnoreCase(role)) {
            dbRole = "SinhVien";
        }

        // Validate strictly: only 1 Admin account exists in the whole system!
        if ("Admin".equalsIgnoreCase(dbRole) || "ADMIN".equalsIgnoreCase(dbRole)) {
            User existing = userDAO.findById(id.trim());
            if (existing == null || (!"ADMIN".equalsIgnoreCase(existing.getVaiTro()) && !"Admin".equalsIgnoreCase(existing.getVaiTro()))) {
                if (userDAO.countAdmin() >= 1) {
                    JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Hệ thống chỉ có DUY NHẤT 1 tài khoản Admin!");
                    return;
                }
            }
        }

        User u;
        if ("SinhVien".equalsIgnoreCase(dbRole) || "SINH_VIEN".equalsIgnoreCase(dbRole)) {
            Student s = new Student();
            s.setMaLop(className != null && !className.trim().isEmpty() ? className.trim() : id.trim());
            s.setNganhHoc(major != null && !major.trim().isEmpty() ? major.trim() : "Công nghệ thông tin");
            u = s;
        } else {
            u = new User();
        }

        u.setMaNguoiDung(id.trim());
        u.setTenDangNhap(username.trim());
        u.setHoTen(name.trim());
        u.setEmail(email.trim());
        u.setSoDienThoai(phone != null ? phone.trim() : "");
        u.setVaiTro(dbRole);
        u.setTrangThaiTaiKhoan("HOAT_DONG");

        if (password != null && !password.trim().isEmpty()) {
            u.setMatKhauHash(PasswordUtil.hashPassword(password.trim()));
        }

        try {
            if (isEdit || userDAO.findById(id.trim()) != null) {
                userDAO.update(u, className, major);
                JsonUtil.sendSuccess(resp, "Đã cập nhật thông tin người dùng", AuthServlet.mapUserToFrontend(u));
            } else {
                if (password == null || password.trim().isEmpty()) {
                    u.setMatKhauHash(PasswordUtil.hashPassword("123456"));
                }
                userDAO.create(u, className, major);
                JsonUtil.sendSuccess(resp, "Đã thêm người dùng thành công", AuthServlet.mapUserToFrontend(u));
            }
        } catch (IllegalArgumentException e) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    private void handleToggleStatus(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String id = null;
        String status = null;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("id")) id = json.get("id").getAsString();
                if (json.has("status")) status = json.get("status").getAsString();
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            id = req.getParameter("id");
            status = req.getParameter("status");
        }

        if (id == null || id.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã tài khoản");
            return;
        }

        String dbStatus = ("active".equalsIgnoreCase(status) || "HOAT_DONG".equalsIgnoreCase(status)) ? "HOAT_DONG" : "BI_KHOA";

        try {
            boolean ok = userDAO.updateStatus(id.trim(), dbStatus);
            if (ok) {
                JsonUtil.sendSuccess(resp, "Đã cập nhật trạng thái tài khoản", null);
            } else {
                JsonUtil.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy người dùng");
            }
        } catch (IllegalArgumentException e) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }
}

