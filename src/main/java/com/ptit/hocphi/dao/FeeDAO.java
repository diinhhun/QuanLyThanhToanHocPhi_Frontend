package com.ptit.hocphi.dao;

import com.ptit.hocphi.config.DBConnection;
import com.ptit.hocphi.model.FeePayment;
import com.ptit.hocphi.model.FeePeriod;

import java.math.BigDecimal;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FeeDAO {

    public List<FeePayment> getFeesByStudent(String maSinhVien, String termId, String status) {
        List<FeePayment> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT k.MA_KHOAN_PHAI_THU, k.TEN_KHOAN_PHAI_THU, k.MA_NGUOI_DUNG, " +
                "k.MA_LOAI_PHI, k.MA_DOT_THU, k.SO_TIEN_PHAI_NOP, k.TRANG_THAI_THANH_TOAN, " +
                "lp.TEN_LOAI_PHI, dt.TEN_DOT_THU, dt.HAN_THANH_TOAN, u.HO_TEN, s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.KHOAN_PHAI_THU k " +
                "JOIN dbo.LOAI_PHI lp ON k.MA_LOAI_PHI = lp.MA_LOAI_PHI " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.SINH_VIEN s ON k.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE k.MA_NGUOI_DUNG = ? ");

        if (termId != null && !termId.isEmpty() && !"all".equalsIgnoreCase(termId)) {
            sql.append("AND (k.MA_DOT_THU = ? OR dt.TEN_DOT_THU LIKE ?) ");
        }
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append("AND k.TRANG_THAI_THANH_TOAN = ? ");
        }
        sql.append("ORDER BY dt.HAN_THANH_TOAN ASC");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql.toString());
            int idx = 1;
            ps.setString(idx++, maSinhVien);
            if (termId != null && !termId.isEmpty() && !"all".equalsIgnoreCase(termId)) {
                ps.setString(idx++, termId);
                ps.setString(idx++, "%" + termId + "%");
            }
            if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
                ps.setString(idx++, status);
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapFee(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public FeePayment getFeeById(String feeId) {
        String sql = "SELECT k.MA_KHOAN_PHAI_THU, k.TEN_KHOAN_PHAI_THU, k.MA_NGUOI_DUNG, " +
                "k.MA_LOAI_PHI, k.MA_DOT_THU, k.SO_TIEN_PHAI_NOP, k.TRANG_THAI_THANH_TOAN, " +
                "lp.TEN_LOAI_PHI, dt.TEN_DOT_THU, dt.HAN_THANH_TOAN, u.HO_TEN, s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.KHOAN_PHAI_THU k " +
                "JOIN dbo.LOAI_PHI lp ON k.MA_LOAI_PHI = lp.MA_LOAI_PHI " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.SINH_VIEN s ON k.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE k.MA_KHOAN_PHAI_THU = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, feeId);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapFee(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public List<FeePeriod> getAllPeriods() {
        List<FeePeriod> list = new ArrayList<>();
        String sql = "SELECT MA_DOT_THU, TEN_DOT_THU, NGAY_BAT_DAU, HAN_THANH_TOAN FROM dbo.DOT_THU_PHI ORDER BY NGAY_BAT_DAU DESC";
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            while (rs.next()) {
                list.add(new FeePeriod(
                        rs.getString("MA_DOT_THU"),
                        rs.getString("TEN_DOT_THU"),
                        rs.getDate("NGAY_BAT_DAU"),
                        rs.getDate("HAN_THANH_TOAN")
                ));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, st, conn);
        }
        return list;
    }

    public Map<String, Object> getFeeStats(String maSinhVien) {
        Map<String, Object> stats = new HashMap<>();
        String sql = "SELECT " +
                "SUM(CASE WHEN TRANG_THAI_THANH_TOAN = 'CHUA_THANH_TOAN' THEN SO_TIEN_PHAI_NOP ELSE 0 END) AS TONG_NO, " +
                "SUM(CASE WHEN TRANG_THAI_THANH_TOAN = 'CHUA_THANH_TOAN' THEN 1 ELSE 0 END) AS SO_KHOAN_CHUA_NOP, " +
                "SUM(CASE WHEN TRANG_THAI_THANH_TOAN = 'DA_THANH_TOAN' THEN 1 ELSE 0 END) AS SO_KHOAN_DA_NOP " +
                "FROM dbo.KHOAN_PHAI_THU WHERE MA_NGUOI_DUNG = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSinhVien);
            rs = ps.executeQuery();
            if (rs.next()) {
                BigDecimal tongNo = rs.getBigDecimal("TONG_NO");
                stats.put("totalDebt", tongNo != null ? tongNo : BigDecimal.ZERO);
                stats.put("unpaidCount", rs.getInt("SO_KHOAN_CHUA_NOP"));
                stats.put("paidCount", rs.getInt("SO_KHOAN_DA_NOP"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return stats;
    }

    private FeePayment mapFee(ResultSet rs) throws SQLException {
        FeePayment f = new FeePayment();
        f.setMaKhoanPhaiThu(rs.getString("MA_KHOAN_PHAI_THU"));
        f.setTenKhoanPhaiThu(rs.getString("TEN_KHOAN_PHAI_THU"));
        f.setMaNguoiDung(rs.getString("MA_NGUOI_DUNG"));
        f.setMaLoaiPhi(rs.getString("MA_LOAI_PHI"));
        f.setMaDotThu(rs.getString("MA_DOT_THU"));
        f.setSoTienPhaiNop(rs.getBigDecimal("SO_TIEN_PHAI_NOP"));
        f.setTrangThaiThanhToan(rs.getString("TRANG_THAI_THANH_TOAN"));
        f.setTenLoaiPhi(rs.getString("TEN_LOAI_PHI"));
        f.setTenDotThu(rs.getString("TEN_DOT_THU"));
        f.setHanThanhToan(rs.getDate("HAN_THANH_TOAN"));
        f.setHoTenSinhVien(rs.getString("HO_TEN"));
        f.setMaLop(rs.getString("MA_LOP"));
        f.setNganhHoc(rs.getString("NGANH_HOC"));
        return f;
    }
}

