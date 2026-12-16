package com.ptit.hocphi.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ptit.hocphi.dao.SupportDAO;
import com.ptit.hocphi.dao.TransactionDAO;
import com.ptit.hocphi.model.PaymentTransaction;
import com.ptit.hocphi.model.SupportRequest;
import com.ptit.hocphi.model.User;
import com.ptit.hocphi.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.BufferedReader;
import java.io.IOException;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "SupportServlet", urlPatterns = {
        "/api/support/student",
        "/api/support/staff",
        "/api/support/detail",
        "/api/support/create",
        "/api/support/reply",
        "/api/support/supplement"
})
public class SupportServlet extends HttpServlet {
    private final SupportDAO supportDAO = new SupportDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    private String getJsonString(JsonObject json, String key) {
        if (json.has(key) && !json.get(key).isJsonNull()) {
            return json.get(key).getAsString();
        }
        return null;
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
            return;
        }

        String path = req.getServletPath();

        if ("/api/support/student".equals(path)) {
            List<PaymentTransaction> failedTx = transactionDAO.getFailedTransactionsByStudent(user.getMaNguoiDung());
            List<SupportRequest> tickets = supportDAO.getRequestsByStudent(user.getMaNguoiDung());

            Map<String, Object> data = new HashMap<>();
            data.put("failedTransactions", failedTx);
            data.put("tickets", tickets);

            JsonUtil.sendSuccess(resp, "OK", data);
        } else if ("/api/support/staff".equals(path)) {
            String filter = req.getParameter("filter"); // all, pending, processing, done
            List<SupportRequest> tickets = supportDAO.getAllRequests(filter, user.getMaNguoiDung());
            Map<String, Integer> counts = supportDAO.getStatusCounts(user.getMaNguoiDung());

            Map<String, Object> data = new HashMap<>();
            data.put("tickets", tickets);
            data.put("counts", counts);
            Map<String, String> curStaff = new HashMap<>();
            curStaff.put("id", user.getMaNguoiDung());
            curStaff.put("name", user.getHoTen());
            data.put("currentStaff", curStaff);

            JsonUtil.sendSuccess(resp, "OK", data);
        } else if ("/api/support/detail".equals(path)) {
            String id = req.getParameter("id");
            if (id == null || id.trim().isEmpty()) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã yêu cầu");
                return;
            }
            SupportRequest reqObj = supportDAO.getRequestById(id.trim());
            if (reqObj == null) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy yêu cầu");
                return;
            }
            JsonUtil.sendSuccess(resp, "OK", reqObj);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
            return;
        }

        String path = req.getServletPath();

        if ("/api/support/create".equals(path)) {
            handleCreate(req, resp, user);
        } else if ("/api/support/reply".equals(path)) {
            handleReply(req, resp, user);
        } else if ("/api/support/supplement".equals(path)) {
            handleSupplement(req, resp, user);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }

    private void handleCreate(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        String subject = null;
        String message = null;
        String txCode = null;
        String billUrl = null;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                subject = getJsonString(json, "subject");
                message = getJsonString(json, "message");
                txCode = getJsonString(json, "txCode");
                billUrl = getJsonString(json, "billUrl");
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            subject = req.getParameter("subject");
            message = req.getParameter("message");
            txCode = req.getParameter("txCode");
            billUrl = req.getParameter("billUrl");
        }

        if (message == null || message.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Nội dung yêu cầu không được để trống");
            return;
        }

        String fullContent = message.trim();
        if (subject != null && !subject.trim().isEmpty()) {
            fullContent = "[" + subject.trim() + "]\n" + fullContent;
        }
        if (txCode != null && !txCode.trim().isEmpty()) {
            fullContent += "\n(Mã giao dịch liên quan: " + txCode.trim() + ")";
        }

        String savedBillPath = null;
        try {
            savedBillPath = BillStorageServlet.saveBillImages(billUrl);
        } catch (IOException e) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Không thể lưu ảnh minh chứng: " + e.getMessage());
            return;
        }

        SupportRequest sr = new SupportRequest();
        sr.setMaNguoiDung(user.getMaNguoiDung());
        sr.setMaGiaoDichLienQuan(txCode != null && !txCode.trim().isEmpty() ? txCode.trim() : null);
        sr.setNoiDungYeuCau(fullContent);
        sr.setDuongDanAnhBill(savedBillPath);
        sr.setThoiGianGuiYeuCau(new Timestamp(System.currentTimeMillis()));
        sr.setTrangThaiYeuCau("CHO_TIEP_NHAN");

        try {
            boolean ok = supportDAO.createRequest(sr);
            if (ok) {
                JsonUtil.sendSuccess(resp, "Gửi yêu cầu hỗ trợ thành công", sr);
            } else {
                JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể lưu yêu cầu hỗ trợ");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    private void handleReply(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        String ticketId = null;
        String status = null;
        String reply = null;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                ticketId = getJsonString(json, "ticketId");
                status = getJsonString(json, "status");
                reply = getJsonString(json, "reply");
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            ticketId = req.getParameter("ticketId");
            status = req.getParameter("status");
            reply = req.getParameter("reply");
        }

        if (ticketId == null || ticketId.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã yêu cầu");
            return;
        }

        try {
            boolean ok = supportDAO.replyRequest(ticketId.trim(), status != null ? status : "DANG_XU_LY", reply != null ? reply.trim() : "", user.getMaNguoiDung());
            if (ok) {
                JsonUtil.sendSuccess(resp, "Đã cập nhật phản hồi hỗ trợ", null);
            } else {
                JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể cập nhật yêu cầu");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }

    private void handleSupplement(HttpServletRequest req, HttpServletResponse resp, User user) throws IOException {
        String ticketId = null;
        String text = null;
        String extraImages = null;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                ticketId = getJsonString(json, "ticketId");
                text = getJsonString(json, "text");
                extraImages = getJsonString(json, "extraImages");
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            ticketId = req.getParameter("ticketId");
            text = req.getParameter("text");
            extraImages = req.getParameter("extraImages");
        }

        if (ticketId == null || ticketId.trim().isEmpty() || text == null || text.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Vui lòng nhập nội dung cần bổ sung");
            return;
        }

        try {
            String savedExtraImages = BillStorageServlet.saveBillImages(extraImages);
            boolean ok = supportDAO.supplementRequest(ticketId.trim(), text.trim(), savedExtraImages);
            if (ok) {
                JsonUtil.sendSuccess(resp, "Đã gửi thông tin bổ sung thành công", null);
            } else {
                JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể cập nhật yêu cầu");
            }
        } catch (IOException e) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Không thể lưu ảnh minh chứng bổ sung: " + e.getMessage());
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }
}

