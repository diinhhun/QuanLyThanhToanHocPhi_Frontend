package com.ptit.hocphi.dao;

import com.ptit.hocphi.config.DBConnection;
import com.ptit.hocphi.model.Receipt;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReceiptDAO {

    public Receipt getReceiptByTransaction(String maGiaoDich) {
        String sql = "SELECT bl.MA_BIEN_LAI, bl.MA_GIAO_DICH, bl.SO_BIEN_LAI, bl.NGAY_PHAT_HANH, bl.DUONG_DAN_TEP_BIEN_LAI, " +
                "gd.THOI_GIAN_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.MA_KHOAN_PHAI_THU, k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, " +
                "dt.TEN_DOT_THU, u.MA_NGUOI_DUNG, u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, " +
                "s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.BIEN_LAI bl " +
                "JOIN dbo.GIAO_DICH_THANH_TOAN gd ON bl.MA_GIAO_DICH = gd.MA_GIAO_DICH " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.SINH_VIEN s ON k.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE bl.MA_GIAO_DICH = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maGiaoDich);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapReceipt(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public Receipt getReceiptByNumber(String soBienLai) {
        String sql = "SELECT bl.MA_BIEN_LAI, bl.MA_GIAO_DICH, bl.SO_BIEN_LAI, bl.NGAY_PHAT_HANH, bl.DUONG_DAN_TEP_BIEN_LAI, " +
                "gd.THOI_GIAN_GIAO_DICH, gd.MA_GIAO_DICH_CONG_TT, " +
                "k.MA_KHOAN_PHAI_THU, k.TEN_KHOAN_PHAI_THU, k.SO_TIEN_PHAI_NOP, " +
                "dt.TEN_DOT_THU, u.MA_NGUOI_DUNG, u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, " +
                "s.MA_LOP, s.NGANH_HOC " +
                "FROM dbo.BIEN_LAI bl " +
                "JOIN dbo.GIAO_DICH_THANH_TOAN gd ON bl.MA_GIAO_DICH = gd.MA_GIAO_DICH " +
                "JOIN dbo.KHOAN_PHAI_THU k ON gd.MA_KHOAN_PHAI_THU = k.MA_KHOAN_PHAI_THU " +
                "JOIN dbo.DOT_THU_PHI dt ON k.MA_DOT_THU = dt.MA_DOT_THU " +
                "JOIN dbo.SINH_VIEN s ON k.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE bl.SO_BIEN_LAI = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, soBienLai);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapReceipt(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    private Receipt mapReceipt(ResultSet rs) throws SQLException {
        Receipt r = new Receipt();
        r.setMaBienLai(rs.getString("MA_BIEN_LAI"));
        r.setMaGiaoDich(rs.getString("MA_GIAO_DICH"));
        r.setSoBienLai(rs.getString("SO_BIEN_LAI"));
        r.setNgayPhatHanh(rs.getTimestamp("NGAY_PHAT_HANH"));
        r.setDuongDanTepBienLai(rs.getString("DUONG_DAN_TEP_BIEN_LAI"));
        r.setThoiGianGiaoDich(rs.getTimestamp("THOI_GIAN_GIAO_DICH"));
        r.setMaKhoanThu(rs.getString("MA_KHOAN_PHAI_THU"));
        r.setTenKhoanThu(rs.getString("TEN_KHOAN_PHAI_THU"));
        r.setSoTien(rs.getBigDecimal("SO_TIEN_PHAI_NOP"));
        r.setTenDotThu(rs.getString("TEN_DOT_THU"));
        r.setMaSinhVien(rs.getString("MA_NGUOI_DUNG"));
        r.setHoTenSinhVien(rs.getString("HO_TEN"));
        r.setEmail(rs.getString("EMAIL"));
        r.setSoDienThoai(rs.getString("SO_DIEN_THOAI"));
        r.setMaLop(rs.getString("MA_LOP"));
        r.setNganhHoc(rs.getString("NGANH_HOC"));
        r.setPhuongThuc("VietQR");
        r.setLookupCode("TRC-" + r.getSoBienLai().replace("-", ""));
        return r;
    }
}

