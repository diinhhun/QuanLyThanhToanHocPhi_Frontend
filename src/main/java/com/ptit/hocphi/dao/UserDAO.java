package com.ptit.hocphi.dao;

import com.ptit.hocphi.config.DBConnection;
import com.ptit.hocphi.model.Student;
import com.ptit.hocphi.model.User;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDAO {

    public User findByUsername(String username) {
        String sql = "SELECT u.MA_NGUOI_DUNG, u.TEN_DANG_NHAP, u.MAT_KHAU_HASH, u.VAI_TRO, " +
                "u.TRANG_THAI_TAI_KHOAN, u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, " +
                "s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.NGUOI_DUNG u " +
                "LEFT JOIN dbo.SINH_VIEN s ON u.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "WHERE LOWER(u.TEN_DANG_NHAP) = LOWER(?)";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public User findById(String userId) {
        String sql = "SELECT u.MA_NGUOI_DUNG, u.TEN_DANG_NHAP, u.MAT_KHAU_HASH, u.VAI_TRO, " +
                "u.TRANG_THAI_TAI_KHOAN, u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, " +
                "s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.NGUOI_DUNG u " +
                "LEFT JOIN dbo.SINH_VIEN s ON u.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "WHERE u.MA_NGUOI_DUNG = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, userId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapUser(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public List<User> findAll() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT u.MA_NGUOI_DUNG, u.TEN_DANG_NHAP, u.MAT_KHAU_HASH, u.VAI_TRO, " +
                "u.TRANG_THAI_TAI_KHOAN, u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, " +
                "s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.NGUOI_DUNG u " +
                "LEFT JOIN dbo.SINH_VIEN s ON u.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "WHERE u.VAI_TRO NOT IN ('ADMIN', 'Admin') " +
                "ORDER BY CASE WHEN u.VAI_TRO IN ('BO_PHAN_HO_TRO', 'BoPhanHoTro') THEN 1 ELSE 2 END, u.MA_NGUOI_DUNG ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapUser(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public int countAdmin() {
        String sql = "SELECT COUNT(*) FROM dbo.NGUOI_DUNG WHERE VAI_TRO = 'ADMIN'";
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            if (rs.next()) {
                return rs.getInt(1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, st, conn);
        }
        return 0;
    }

    public boolean create(User user, String maLop, String nganhHoc) throws SQLException {
        // Enforce rule: only 1 admin account exists!
        if ("ADMIN".equalsIgnoreCase(user.getVaiTro()) && countAdmin() >= 1) {
            throw new IllegalArgumentException("Hệ thống chỉ cho phép duy nhất 1 tài khoản Admin!");
        }

        String insertUserSql = "INSERT INTO dbo.NGUOI_DUNG (MA_NGUOI_DUNG, TEN_DANG_NHAP, MAT_KHAU_HASH, " +
                "VAI_TRO, TRANG_THAI_TAI_KHOAN, HO_TEN, EMAIL, SO_DIEN_THOAI) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        String insertStudentSql = "INSERT INTO dbo.SINH_VIEN (MA_NGUOI_DUNG, MA_LOP, NGANH_HOC) VALUES (?, ?, ?)";

        Connection conn = null;
        PreparedStatement psUser = null;
        PreparedStatement psStudent = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            psUser = conn.prepareStatement(insertUserSql);
            psUser.setString(1, user.getMaNguoiDung());
            psUser.setString(2, user.getTenDangNhap());
            psUser.setString(3, user.getMatKhauHash());
            psUser.setString(4, user.getVaiTro());
            psUser.setString(5, user.getTrangThaiTaiKhoan() != null ? user.getTrangThaiTaiKhoan() : "HOAT_DONG");
            psUser.setString(6, user.getHoTen());
            psUser.setString(7, user.getEmail());
            psUser.setString(8, user.getSoDienThoai());
            psUser.executeUpdate();

            if ("SINH_VIEN".equalsIgnoreCase(user.getVaiTro()) || "SinhVien".equalsIgnoreCase(user.getVaiTro())) {
                psStudent = conn.prepareStatement(insertStudentSql);
                psStudent.setString(1, user.getMaNguoiDung());
                psStudent.setString(2, maLop != null ? maLop : user.getMaNguoiDung());
                psStudent.setString(3, nganhHoc != null ? nganhHoc : "Chưa phân ngành");
                psStudent.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            DBConnection.close(psStudent, psUser, conn);
        }
    }

    public boolean update(User user, String maLop, String nganhHoc) throws SQLException {
        User existing = findById(user.getMaNguoiDung());
        if (existing == null) {
            return false;
        }

        // Prevent adding a second admin
        if (!"ADMIN".equalsIgnoreCase(existing.getVaiTro()) && !"Admin".equalsIgnoreCase(existing.getVaiTro())
                && ("ADMIN".equalsIgnoreCase(user.getVaiTro()) || "Admin".equalsIgnoreCase(user.getVaiTro()))) {
            if (countAdmin() >= 1) {
                throw new IllegalArgumentException("Hệ thống chỉ cho phép duy nhất 1 tài khoản Admin!");
            }
        }

        StringBuilder updateUserSql = new StringBuilder("UPDATE dbo.NGUOI_DUNG SET TEN_DANG_NHAP = ?, HO_TEN = ?, EMAIL = ?, SO_DIEN_THOAI = ?");
        if (user.getMatKhauHash() != null && !user.getMatKhauHash().isEmpty()) {
            updateUserSql.append(", MAT_KHAU_HASH = ?");
        }
        if (user.getVaiTro() != null && !user.getVaiTro().isEmpty()) {
            updateUserSql.append(", VAI_TRO = ?");
        }
        if (user.getTrangThaiTaiKhoan() != null && !user.getTrangThaiTaiKhoan().isEmpty()) {
            updateUserSql.append(", TRANG_THAI_TAI_KHOAN = ?");
        }
        updateUserSql.append(" WHERE MA_NGUOI_DUNG = ?");

        Connection conn = null;
        PreparedStatement psUser = null;
        PreparedStatement psStudent = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            psUser = conn.prepareStatement(updateUserSql.toString());
            int idx = 1;
            psUser.setString(idx++, user.getTenDangNhap());
            psUser.setString(idx++, user.getHoTen());
            psUser.setString(idx++, user.getEmail());
            psUser.setString(idx++, user.getSoDienThoai());
            if (user.getMatKhauHash() != null && !user.getMatKhauHash().isEmpty()) {
                psUser.setString(idx++, user.getMatKhauHash());
            }
            if (user.getVaiTro() != null && !user.getVaiTro().isEmpty()) {
                psUser.setString(idx++, user.getVaiTro());
            }
            if (user.getTrangThaiTaiKhoan() != null && !user.getTrangThaiTaiKhoan().isEmpty()) {
                psUser.setString(idx++, user.getTrangThaiTaiKhoan());
            }
            psUser.setString(idx, user.getMaNguoiDung());
            psUser.executeUpdate();

            if ("SINH_VIEN".equalsIgnoreCase(user.getVaiTro()) || "SinhVien".equalsIgnoreCase(user.getVaiTro())) {
                String mergeStudentSql = "IF EXISTS (SELECT 1 FROM dbo.SINH_VIEN WHERE MA_NGUOI_DUNG = ?) " +
                        "UPDATE dbo.SINH_VIEN SET MA_LOP = ?, NGANH_HOC = ? WHERE MA_NGUOI_DUNG = ? " +
                        "ELSE INSERT INTO dbo.SINH_VIEN (MA_NGUOI_DUNG, MA_LOP, NGANH_HOC) VALUES (?, ?, ?)";
                psStudent = conn.prepareStatement(mergeStudentSql);
                psStudent.setString(1, user.getMaNguoiDung());
                psStudent.setString(2, maLop);
                psStudent.setString(3, nganhHoc);
                psStudent.setString(4, user.getMaNguoiDung());
                psStudent.setString(5, user.getMaNguoiDung());
                psStudent.setString(6, maLop);
                psStudent.setString(7, nganhHoc);
                psStudent.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            DBConnection.close(psStudent, psUser, conn);
        }
    }

    public boolean updateProfile(String userId, String hoTen, String email, String phone) throws SQLException {
        String sql = "UPDATE dbo.NGUOI_DUNG SET HO_TEN = ?, EMAIL = ?, SO_DIEN_THOAI = ? WHERE MA_NGUOI_DUNG = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, hoTen);
            ps.setString(2, email);
            ps.setString(3, phone);
            ps.setString(4, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public boolean updateStatus(String userId, String status) throws SQLException {
        User user = findById(userId);
        if (user != null && ("ADMIN".equalsIgnoreCase(user.getVaiTro()) || "Admin".equalsIgnoreCase(user.getVaiTro()))
                && !"HOAT_DONG".equalsIgnoreCase(status)) {
            throw new IllegalArgumentException("Không thể khóa tài khoản Quản trị viên duy nhất của hệ thống!");
        }

        String sql = "UPDATE dbo.NGUOI_DUNG SET TRANG_THAI_TAI_KHOAN = ? WHERE MA_NGUOI_DUNG = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, status);
            ps.setString(2, userId);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    private User mapUser(ResultSet rs) throws SQLException {
        String vaiTro = rs.getString("VAI_TRO");
        if ("SINH_VIEN".equalsIgnoreCase(vaiTro) || "SinhVien".equalsIgnoreCase(vaiTro)) {
            Student s = new Student();
            s.setMaNguoiDung(rs.getString("MA_NGUOI_DUNG"));
            s.setTenDangNhap(rs.getString("TEN_DANG_NHAP"));
            s.setMatKhauHash(rs.getString("MAT_KHAU_HASH"));
            s.setVaiTro(vaiTro);
            s.setTrangThaiTaiKhoan(rs.getString("TRANG_THAI_TAI_KHOAN"));
            s.setHoTen(rs.getString("HO_TEN"));
            s.setEmail(rs.getString("EMAIL"));
            s.setSoDienThoai(rs.getString("SO_DIEN_THOAI"));
            s.setMaLop(rs.getString("MA_LOP"));
            s.setNganhHoc(rs.getString("NGANH_HOC"));
            return s;
        } else {
            User u = new User();
            u.setMaNguoiDung(rs.getString("MA_NGUOI_DUNG"));
            u.setTenDangNhap(rs.getString("TEN_DANG_NHAP"));
            u.setMatKhauHash(rs.getString("MAT_KHAU_HASH"));
            u.setVaiTro(vaiTro);
            u.setTrangThaiTaiKhoan(rs.getString("TRANG_THAI_TAI_KHOAN"));
            u.setHoTen(rs.getString("HO_TEN"));
            u.setEmail(rs.getString("EMAIL"));
            u.setSoDienThoai(rs.getString("SO_DIEN_THOAI"));
            return u;
        }
    }
}

