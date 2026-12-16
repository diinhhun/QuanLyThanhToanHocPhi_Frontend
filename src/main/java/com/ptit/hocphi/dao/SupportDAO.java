package com.ptit.hocphi.dao;

import com.ptit.hocphi.config.DBConnection;
import com.ptit.hocphi.model.SupportRequest;

import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SupportDAO {

    private static final Map<String, String> staffNameCache = new HashMap<>();

    public synchronized String getStaffName(String staffId) {
        if (staffId == null || staffId.trim().isEmpty()) return null;
        if (staffNameCache.containsKey(staffId)) {
            return staffNameCache.get(staffId);
        }
        String sql = "SELECT HO_TEN FROM dbo.NGUOI_DUNG WHERE MA_NGUOI_DUNG = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, staffId);
            rs = ps.executeQuery();
            if (rs.next()) {
                String name = rs.getString("HO_TEN");
                staffNameCache.put(staffId, name);
                return name;
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return staffId;
    }

    public List<SupportRequest> getRequestsByStudent(String maSinhVien) {
        List<SupportRequest> list = new ArrayList<>();
        String sql = "SELECT y.MA_YEU_CAU_HO_TRO, y.MA_NGUOI_DUNG, y.MA_GIAO_DICH, y.NOI_DUNG_YEU_CAU, " +
                "y.DUONG_DAN_ANH_BILL, y.THOI_GIAN_GUI_YEU_CAU, y.TRANG_THAI_YEU_CAU, " +
                "y.PHAN_HOI_HO_TRO, y.THOI_GIAN_PHAN_HOI, " +
                "u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, s.MA_LOP " +
                "FROM dbo.YEU_CAU_HO_TRO y " +
                "JOIN dbo.SINH_VIEN s ON y.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE y.MA_NGUOI_DUNG = ? " +
                "ORDER BY y.THOI_GIAN_GUI_YEU_CAU DESC";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maSinhVien);
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapSupport(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public List<SupportRequest> getAllRequests(String statusFilter, String staffId) {
        List<SupportRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder("SELECT y.MA_YEU_CAU_HO_TRO, y.MA_NGUOI_DUNG, y.MA_GIAO_DICH, y.NOI_DUNG_YEU_CAU, " +
                "y.DUONG_DAN_ANH_BILL, y.THOI_GIAN_GUI_YEU_CAU, y.TRANG_THAI_YEU_CAU, " +
                "y.PHAN_HOI_HO_TRO, y.THOI_GIAN_PHAN_HOI, " +
                "u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, s.MA_LOP " +
                "FROM dbo.YEU_CAU_HO_TRO y " +
                "JOIN dbo.SINH_VIEN s ON y.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG ");

        String dbStatus = mapStatusToDb(statusFilter);
        boolean filterByStaff = false;

        if ("CHO_TIEP_NHAN".equalsIgnoreCase(dbStatus)) {
            // Danh sách chờ tiếp nhận là chung cho mọi nhân viên
            sql.append("WHERE y.TRANG_THAI_YEU_CAU = 'CHO_TIEP_NHAN' ");
        } else if ("DANG_XU_LY".equalsIgnoreCase(dbStatus)) {
            // Danh sách đang xử lý: chỉ của nhân viên đang đăng nhập
            sql.append("WHERE y.TRANG_THAI_YEU_CAU = 'DANG_XU_LY' ");
            if (staffId != null && !staffId.isEmpty()) {
                sql.append("AND CHARINDEX(?, CAST(y.PHAN_HOI_HO_TRO AS NVARCHAR(MAX))) = 1 ");
                filterByStaff = true;
            }
        } else if ("DA_GIAI_QUYET".equalsIgnoreCase(dbStatus)) {
            // Danh sách đã giải quyết: chỉ của nhân viên đang đăng nhập
            sql.append("WHERE y.TRANG_THAI_YEU_CAU = 'DA_GIAI_QUYET' ");
            if (staffId != null && !staffId.isEmpty()) {
                sql.append("AND CHARINDEX(?, CAST(y.PHAN_HOI_HO_TRO AS NVARCHAR(MAX))) = 1 ");
                filterByStaff = true;
            }
        }
        // statusFilter == "all": hiện tất cả yêu cầu (danh sách chung)

        sql.append("ORDER BY CASE y.TRANG_THAI_YEU_CAU WHEN 'CHO_TIEP_NHAN' THEN 1 WHEN 'DANG_XU_LY' THEN 2 ELSE 3 END, y.THOI_GIAN_GUI_YEU_CAU DESC");

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql.toString());
            if (filterByStaff) {
                ps.setString(1, "[" + staffId + "]");
            }
            rs = ps.executeQuery();
            while (rs.next()) {
                list.add(mapSupport(rs));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return list;
    }

    public List<SupportRequest> getAllRequests(String statusFilter) {
        return getAllRequests(statusFilter, null);
    }

    public SupportRequest getRequestById(String maYeuCau) {
        String sql = "SELECT y.MA_YEU_CAU_HO_TRO, y.MA_NGUOI_DUNG, y.MA_GIAO_DICH, y.NOI_DUNG_YEU_CAU, " +
                "y.DUONG_DAN_ANH_BILL, y.THOI_GIAN_GUI_YEU_CAU, y.TRANG_THAI_YEU_CAU, " +
                "y.PHAN_HOI_HO_TRO, y.THOI_GIAN_PHAN_HOI, " +
                "u.HO_TEN, u.EMAIL, u.SO_DIEN_THOAI, s.MA_LOP " +
                "FROM dbo.YEU_CAU_HO_TRO y " +
                "JOIN dbo.SINH_VIEN s ON y.MA_NGUOI_DUNG = s.MA_NGUOI_DUNG " +
                "JOIN dbo.NGUOI_DUNG u ON s.MA_NGUOI_DUNG = u.MA_NGUOI_DUNG " +
                "WHERE y.MA_YEU_CAU_HO_TRO = ?";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, maYeuCau);
            rs = ps.executeQuery();
            if (rs.next()) {
                return mapSupport(rs);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return null;
    }

    public synchronized String getNextId() {
        String sql = "SELECT MAX(CAST(SUBSTRING(MA_YEU_CAU_HO_TRO, 3, 10) AS INT)) FROM dbo.YEU_CAU_HO_TRO WHERE MA_YEU_CAU_HO_TRO LIKE 'YC%'";
        Connection conn = null;
        Statement st = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            st = conn.createStatement();
            rs = st.executeQuery(sql);
            int max = 0;
            if (rs.next()) {
                max = rs.getInt(1);
            }
            return "YC" + String.format("%02d", max + 1);
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, st, conn);
        }
        return "YC" + (System.currentTimeMillis() % 10000);
    }

    private boolean transactionExists(Connection conn, String maGiaoDich) throws SQLException {
        if (maGiaoDich == null || maGiaoDich.trim().isEmpty()) return false;
        String sql = "SELECT 1 FROM dbo.GIAO_DICH_THANH_TOAN WHERE MA_GIAO_DICH = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, maGiaoDich.trim());
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean createRequest(SupportRequest req) throws SQLException {
        if (req.getMaYeuCauHoTro() == null || req.getMaYeuCauHoTro().isEmpty()) {
            req.setMaYeuCauHoTro(getNextId());
        }
        String sql = "INSERT INTO dbo.YEU_CAU_HO_TRO (MA_YEU_CAU_HO_TRO, MA_NGUOI_DUNG, MA_GIAO_DICH, NOI_DUNG_YEU_CAU, " +
                "DUONG_DAN_ANH_BILL, THOI_GIAN_GUI_YEU_CAU, TRANG_THAI_YEU_CAU) " +
                "VALUES (?, ?, ?, ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            String validTx = null;
            if (transactionExists(conn, req.getMaGiaoDichLienQuan())) {
                validTx = req.getMaGiaoDichLienQuan().trim();
            }
            req.setMaGiaoDichLienQuan(validTx);

            ps = conn.prepareStatement(sql);
            ps.setString(1, req.getMaYeuCauHoTro());
            ps.setString(2, req.getMaNguoiDung());
            if (validTx != null) {
                ps.setString(3, validTx);
            } else {
                ps.setNull(3, Types.VARCHAR);
            }
            ps.setString(4, req.getNoiDungYeuCau());
            ps.setString(5, req.getDuongDanAnhBill());
            ps.setTimestamp(6, req.getThoiGianGuiYeuCau() != null ? req.getThoiGianGuiYeuCau() : new Timestamp(System.currentTimeMillis()));
            ps.setString(7, req.getTrangThaiYeuCau() != null ? req.getTrangThaiYeuCau() : "CHO_TIEP_NHAN");
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public boolean replyRequest(String maYeuCau, String status, String phanHoi, String staffId) throws SQLException {
        String dbStatus = mapStatusToDb(status);
        String finalPhanHoi = phanHoi;
        if (staffId != null && !staffId.isEmpty()) {
            String prefix = "[" + staffId + "]";
            if (finalPhanHoi == null || !finalPhanHoi.startsWith(prefix)) {
                finalPhanHoi = prefix + "\n" + (finalPhanHoi != null ? finalPhanHoi : "");
            }
        }
        String sql = "UPDATE dbo.YEU_CAU_HO_TRO SET TRANG_THAI_YEU_CAU = ?, PHAN_HOI_HO_TRO = ?, THOI_GIAN_PHAN_HOI = ? WHERE MA_YEU_CAU_HO_TRO = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, dbStatus);
            ps.setString(2, finalPhanHoi);
            ps.setTimestamp(3, new Timestamp(System.currentTimeMillis()));
            ps.setString(4, maYeuCau);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public boolean replyRequest(String maYeuCau, String status, String phanHoi) throws SQLException {
        return replyRequest(maYeuCau, status, phanHoi, null);
    }

    public boolean supplementRequest(String maYeuCau, String text, String extraImages) throws SQLException {
        SupportRequest existing = getRequestById(maYeuCau);
        if (existing == null) return false;

        String oldContent = existing.getNoiDungYeuCau() != null ? existing.getNoiDungYeuCau() : "";
        String timestampStr = new java.text.SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new java.util.Date());
        String newContent = oldContent + "\n\n[Sinh viên bổ sung " + timestampStr + "]:\n" + text;

        String newImages = existing.getDuongDanAnhBill();
        if (extraImages != null && !extraImages.trim().isEmpty()) {
            if (newImages == null || newImages.trim().isEmpty()) {
                newImages = extraImages.trim();
            } else {
                List<String> combined = new ArrayList<>();
                if (newImages.trim().startsWith("[") && newImages.trim().endsWith("]")) {
                    try {
                        String[] items = new com.google.gson.Gson().fromJson(newImages, String[].class);
                        if (items != null) combined.addAll(java.util.Arrays.asList(items));
                    } catch (Exception ignored) { combined.add(newImages); }
                } else {
                    combined.add(newImages);
                }
                if (extraImages.trim().startsWith("[") && extraImages.trim().endsWith("]")) {
                    try {
                        String[] items = new com.google.gson.Gson().fromJson(extraImages, String[].class);
                        if (items != null) combined.addAll(java.util.Arrays.asList(items));
                    } catch (Exception ignored) { combined.add(extraImages); }
                } else {
                    combined.add(extraImages);
                }
                newImages = new com.google.gson.Gson().toJson(combined);
            }
        }

        if (newImages != null && newImages.length() > 255) {
            throw new SQLException("Tổng số lượng ảnh đính kèm vượt quá giới hạn lưu trữ cho một yêu cầu (tối đa khoảng 8 ảnh).");
        }

        String sql = "UPDATE dbo.YEU_CAU_HO_TRO SET NOI_DUNG_YEU_CAU = ?, DUONG_DAN_ANH_BILL = ? WHERE MA_YEU_CAU_HO_TRO = ?";
        Connection conn = null;
        PreparedStatement ps = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            ps.setString(1, newContent);
            ps.setString(2, newImages);
            ps.setString(3, maYeuCau);
            return ps.executeUpdate() > 0;
        } finally {
            DBConnection.close(ps, conn);
        }
    }

    public Map<String, Integer> getStatusCounts(String staffId) {
        Map<String, Integer> counts = new HashMap<>();
        counts.put("all", 0);
        counts.put("pending", 0);
        counts.put("processing", 0);
        counts.put("done", 0);

        String sql = "SELECT " +
                "COUNT(*) AS total_all, " +
                "COUNT(CASE WHEN TRANG_THAI_YEU_CAU = 'CHO_TIEP_NHAN' THEN 1 END) AS total_pending, " +
                "COUNT(CASE WHEN TRANG_THAI_YEU_CAU = 'DANG_XU_LY' AND CHARINDEX(?, CAST(PHAN_HOI_HO_TRO AS NVARCHAR(MAX))) = 1 THEN 1 END) AS total_processing, " +
                "COUNT(CASE WHEN TRANG_THAI_YEU_CAU = 'DA_GIAI_QUYET' AND CHARINDEX(?, CAST(PHAN_HOI_HO_TRO AS NVARCHAR(MAX))) = 1 THEN 1 END) AS total_done " +
                "FROM dbo.YEU_CAU_HO_TRO";

        Connection conn = null;
        PreparedStatement ps = null;
        ResultSet rs = null;
        try {
            conn = DBConnection.getConnection();
            ps = conn.prepareStatement(sql);
            String prefix = (staffId != null && !staffId.isEmpty()) ? ("[" + staffId + "]") : "[";
            ps.setString(1, prefix);
            ps.setString(2, prefix);
            rs = ps.executeQuery();
            if (rs.next()) {
                counts.put("all", rs.getInt("total_all"));
                counts.put("pending", rs.getInt("total_pending"));
                counts.put("processing", rs.getInt("total_processing"));
                counts.put("done", rs.getInt("total_done"));
            }
        } catch (SQLException e) {
            e.printStackTrace();
        } finally {
            DBConnection.close(rs, ps, conn);
        }
        return counts;
    }

    public Map<String, Integer> getStatusCounts() {
        return getStatusCounts(null);
    }

    public static String mapStatusToDb(String input) {
        if ("pending".equalsIgnoreCase(input) || "CHO_TIEP_NHAN".equalsIgnoreCase(input)) return "CHO_TIEP_NHAN";
        if ("processing".equalsIgnoreCase(input) || "DANG_XU_LY".equalsIgnoreCase(input)) return "DANG_XU_LY";
        if ("done".equalsIgnoreCase(input) || "DA_GIAI_QUYET".equalsIgnoreCase(input)) return "DA_GIAI_QUYET";
        return input;
    }

    public static String mapStatusToFrontend(String input) {
        if ("CHO_TIEP_NHAN".equalsIgnoreCase(input)) return "pending";
        if ("DANG_XU_LY".equalsIgnoreCase(input)) return "processing";
        if ("DA_GIAI_QUYET".equalsIgnoreCase(input)) return "done";
        return input;
    }

    private SupportRequest mapSupport(ResultSet rs) throws SQLException {
        SupportRequest s = new SupportRequest();
        s.setMaYeuCauHoTro(rs.getString("MA_YEU_CAU_HO_TRO"));
        s.setMaNguoiDung(rs.getString("MA_NGUOI_DUNG"));
        try {
            s.setMaGiaoDichLienQuan(rs.getString("MA_GIAO_DICH"));
        } catch (SQLException ignored) {}
        s.setNoiDungYeuCau(rs.getString("NOI_DUNG_YEU_CAU"));
        s.setDuongDanAnhBill(rs.getString("DUONG_DAN_ANH_BILL"));
        s.setThoiGianGuiYeuCau(rs.getTimestamp("THOI_GIAN_GUI_YEU_CAU"));
        s.setTrangThaiYeuCau(rs.getString("TRANG_THAI_YEU_CAU"));
        s.setThoiGianPhanHoi(rs.getTimestamp("THOI_GIAN_PHAN_HOI"));
        s.setHoTenSinhVien(rs.getString("HO_TEN"));
        s.setEmail(rs.getString("EMAIL"));
        s.setSoDienThoai(rs.getString("SO_DIEN_THOAI"));
        s.setMaLop(rs.getString("MA_LOP"));

        String rawPhanHoi = rs.getString("PHAN_HOI_HO_TRO");
        if (rawPhanHoi != null && rawPhanHoi.startsWith("[") && rawPhanHoi.indexOf(']') > 1) {
            int closeIdx = rawPhanHoi.indexOf(']');
            String staffId = rawPhanHoi.substring(1, closeIdx).trim();
            String cleanText = rawPhanHoi.substring(closeIdx + 1).trim();
            s.setMaNguoiXuLy(staffId);
            s.setTenNguoiXuLy(getStaffName(staffId));
            s.setPhanHoiHoTro(cleanText);
        } else {
            s.setPhanHoiHoTro(rawPhanHoi);
        }

        return s;
    }
}
