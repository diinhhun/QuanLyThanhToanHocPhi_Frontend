package com.ptit.hocphi.dao;

import com.ptit.hocphi.config.DBConnection;
import com.ptit.hocphi.model.PaymentTransaction;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TransactionDAO {

    public List<PaymentTransaction> getTransactionsByStudent(String maSinhVien, String termId, String status) {
        List<PaymentTransaction> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT gd.MA_GIAO_DICH, gd.MA_KHOAN_PHAI_THU, gd.THOI_GIAN_GIAO_DICH, " +
                "gd.TRANG_THAI_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, dt.TEN_DOT_THU, " +
                "k.MA_NGUOI_DUNG, u.HO_TEN, bl.SO_BIEN_LAI " +
                "FROM dbo.GIAO_DICH_THANH_TOAN gd " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.NGUOI_DUNG u ON k.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "LEFT JOIN dbo.BIEN_LAI bl ON gd.MA_GIAO_DICH = bl.MA_GIAO_DICH " +
                "WHERE k.MA_NGUOI_DUNG = ? ");

        if (termId != null && !termId.isEmpty() && !"all".equalsIgnoreCase(termId)) {
            sql.append("AND (k.MA_DOT_THU = ? OR dt.TEN_DOT_THU LIKE ?) ");
        }
        if (status != null && !status.isEmpty() && !"all".equalsIgnoreCase(status)) {
            sql.append("AND gd.TRANG_THAI_GIAO_DICH = ? ");
        }
        sql.append("ORDER BY gd.THOI_GIAN_GIAO_DICH DESC");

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
                list.add(mapTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public PaymentTransaction getTransactionById(String maGiaoDich) {
        String sql = "SELECT gd.MA_GIAO_DICH, gd.MA_KHOAN_PHAI_THU, gd.THOI_GIAN_GIAO_DICH, " +
                "gd.TRANG_THAI_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, dt.TEN_DOT_THU, " +
                "k.MA_NGUOI_DUNG, u.HO_TEN, bl.SO_BIEN_LAI " +
                "FROM dbo.GIAO_DICH_THANH_TOAN gd " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.NGUOI_DUNG u ON k.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "LEFT JOIN dbo.BIEN_LAI bl ON gd.MA_GIAO_DICH = bl.MA_GIAO_DICH " +
                "WHERE gd.MA_GIAO_DICH = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maGiaoDich);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapTransaction(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public List<PaymentTransaction> getFailedTransactionsByStudent(String maSinhVien) {
        List<PaymentTransaction> list = new ArrayList<>();
        String sql = "SELECT gd.MA_GIAO_DICH, gd.MA_KHOAN_PHAI_THU, gd.THOI_GIAN_GIAO_DICH, " +
                "gd.TRANG_THAI_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, dt.TEN_DOT_THU, " +
                "k.MA_NGUOI_DUNG, u.HO_TEN, bl.SO_BIEN_LAI " +
                "FROM dbo.GIAO_DICH_THANH_TOAN gd " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.NGUOI_DUNG u ON k.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "LEFT JOIN dbo.BIEN_LAI bl ON gd.MA_GIAO_DICH = bl.MA_GIAO_DICH " +
                "WHERE k.MA_NGUOI_DUNG = ? AND gd.TRANG_THAI_GIAO_DICH = 'THAT_BAI' " +
                "ORDER BY gd.THOI_GIAN_GIAO_DICH DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSinhVien);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public List<PaymentTransaction> getTransactionsByFee(String maKhoanPhaiThu) {
        List<PaymentTransaction> list = new ArrayList<>();
        String sql = "SELECT gd.MA_GIAO_DICH, gd.MA_KHOAN_PHAI_THU, gd.THOI_GIAN_GIAO_DICH, " +
                "gd.TRANG_THAI_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, dt.TEN_DOT_THU, " +
                "k.MA_NGUOI_DUNG, u.HO_TEN, bl.SO_BIEN_LAI " +
                "FROM dbo.GIAO_DICH_THANH_TOAN gd " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.NGUOI_DUNG u ON k.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "LEFT JOIN dbo.BIEN_LAI bl ON gd.MA_GIAO_DICH = bl.MA_GIAO_DICH " +
                "WHERE gd.MA_KHOAN_PHAI_THU = ? " +
                "ORDER BY gd.THOI_GIAN_GIAO_DICH ASC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maKhoanPhaiThu);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapTransaction(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public boolean processPayment(String maKhoanPhaiThu, String maGiaoDich, String maGiaoDichCongTT, boolean isSuccess) throws SQLException {
        Connection conn = null;
        PreparedStatement psInsertGd = null;
        PreparedStatement psUpdateKp = null;
        PreparedStatement psInsertBl = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false);

            // 0. Idempotency Check
            String checkTxSql = "SELECT TRANG_THAI_GIAO_DICH FROM dbo.GIAO_DICH_THANH_TOAN WHERE MA_GIAO_DICH = ?";
            try (PreparedStatement psCheck = conn.prepareStatement(checkTxSql)) {
                psCheck.setString(1, maGiaoDich);
                try (ResultSet rsCheck = psCheck.executeQuery()) {
                    if (rsCheck.next() && "THANH_CONG".equalsIgnoreCase(rsCheck.getString(1))) {
                        conn.rollback();
                        return true;
                    }
                }
            }

            if (isSuccess) {
                String checkFeeSql = "SELECT TRANG_THAI_THANH_TOAN FROM dbo.KHOAN_PHAI_THU WHERE MA_KHOAN_PHAI_THU = ?";
                try (PreparedStatement psFee = conn.prepareStatement(checkFeeSql)) {
                    psFee.setString(1, maKhoanPhaiThu);
                    try (ResultSet rsFee = psFee.executeQuery()) {
                        if (rsFee.next() && "DA_THANH_TOAN".equalsIgnoreCase(rsFee.getString(1))) {
                            conn.rollback();
                            return true;
                        }
                    }
                }
            }

            String status = isSuccess ? "THANH_CONG" : "THAT_BAI";
            Timestamp now = new Timestamp(System.currentTimeMillis());

            // 1. Insert GIAO_DICH_THANH_TOAN
            String insertGdSql = "INSERT INTO dbo.GIAO_DICH_THANH_TOAN (MA_GIAO_DICH, MA_KHOAN_PHAI_THU, " +
                    "THOI_GIAN_GIAO_DICH, TRANG_THAI_GIAO_DICH, MA_GIAO_DICH_CONG_TT) " +
                    "VALUES (?, ?, ?, ?, ?)";
            psInsertGd = conn.prepareStatement(insertGdSql);
            psInsertGd.setString(1, maGiaoDich);
            psInsertGd.setString(2, maKhoanPhaiThu);
            psInsertGd.setTimestamp(3, now);
            psInsertGd.setString(4, status);
            psInsertGd.setString(5, maGiaoDichCongTT != null && !maGiaoDichCongTT.isEmpty() ? maGiaoDichCongTT : "PAY_" + System.currentTimeMillis());
            psInsertGd.executeUpdate();

            if (isSuccess) {
                // 2. Update KHOAN_PHAI_THU
                String updateKpSql = "UPDATE dbo.KHOAN_PHAI_THU SET TRANG_THAI_THANH_TOAN = 'DA_THANH_TOAN' WHERE MA_KHOAN_PHAI_THU = ?";
                psUpdateKp = conn.prepareStatement(updateKpSql);
                psUpdateKp.setString(1, maKhoanPhaiThu);
                psUpdateKp.executeUpdate();

                // 3. Insert BIEN_LAI
                String countBlSql = "SELECT COUNT(*) FROM dbo.BIEN_LAI";
                Statement st = conn.createStatement();
                ResultSet rsCount = st.executeQuery(countBlSql);
                int count = 1;
                if (rsCount.next()) count = rsCount.getInt(1) + 1;
                rsCount.close();
                st.close();

                String maBienLai = "BL" + String.format("%03d", count);
                String soBienLai = "BL-2026-" + String.format("%04d", count);
                String duongDan = "/storage/receipts/2026/" + soBienLai + ".pdf";

                String insertBlSql = "INSERT INTO dbo.BIEN_LAI (MA_BIEN_LAI, MA_GIAO_DICH, SO_BIEN_LAI, NGAY_PHAT_HANH, DUONG_DAN_TEP_BIEN_LAI) " +
                        "VALUES (?, ?, ?, ?, ?)";
                psInsertBl = conn.prepareStatement(insertBlSql);
                psInsertBl.setString(1, maBienLai);
                psInsertBl.setString(2, maGiaoDich);
                psInsertBl.setString(3, soBienLai);
                psInsertBl.setTimestamp(4, now);
                psInsertBl.setString(5, duongDan);
                psInsertBl.executeUpdate();
            }

            conn.commit();
            return true;
        } catch (SQLException e) {
            if (conn != null) conn.rollback();
            throw e;
        } finally {
            DBConnection.close(psInsertBl, psUpdateKp, psInsertGd, conn);
        }
    }

    public boolean cancelPayment(String maKhoanPhaiThu, String maGiaoDich) throws SQLException {
        String sql = "INSERT INTO dbo.GIAO_DICH_THANH_TOAN (MA_GIAO_DICH, MA_KHOAN_PHAI_THU, " +
                "THOI_GIAN_GIAO_DICH, TRANG_THAI_GIAO_DICH, MA_GIAO_DICH_CONG_TT) " +
                "VALUES (?, ?, ?, 'DA_HUY', ?)";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maGiaoDich);
            ps.setString(2, maKhoanPhaiThu);
            ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            ps.setString(4, "CANCEL_" + System.currentTimeMillis());
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    private PaymentTransaction mapTransaction(ResultSet rs) throws SQLException {
        PaymentTransaction t = new PaymentTransaction();
        t.setMaGiaoDich(rs.getString("MA_GIAO_DICH"));
        t.setMaKhoanPhaiThu(rs.getString("MA_KHOAN_PHAI_THU"));
        t.setThoiGianGiaoDich(rs.getTimestamp("THOI_GIAN_GIAO_DICH"));
        t.setTrangThaiGiaoDich(rs.getString("TRANG_THAI_GIAO_DICH"));
        t.setMaGiaoDichCongTT(rs.getString("MA_GIAO_DICH_CONG_TT"));
        t.setTenKhoanThu(rs.getString("TEN_KHOAN_PHAI_THU"));
        t.setSoTien(rs.getBigDecimal("SO_TIEN_PHAI_NOP"));
        t.setTenDotThu(rs.getString("TEN_DOT_THU"));
        t.setMaSinhVien(rs.getString("MA_NGUOI_DUNG"));
        t.setHoTenSinhVien(rs.getString("HO_TEN"));
        t.setSoBienLai(rs.getString("SO_BIEN_LAI"));
        t.setPhuongThuc("VietQR");
        return t;
    }
}

