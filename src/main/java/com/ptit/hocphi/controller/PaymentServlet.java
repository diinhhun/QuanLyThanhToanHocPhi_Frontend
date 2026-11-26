package com.ptit.hocphi.controller;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.ptit.hocphi.dao.TransactionDAO;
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
import java.util.HashMap;
import java.util.Map;

@WebServlet(name = "PaymentServlet", urlPatterns = {"/api/payment/confirm", "/api/payment/cancel"})
public class PaymentServlet extends HttpServlet {
    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
            return;
        }

        String path = req.getServletPath();

        String feeId = null;
        String txCode = null;
        String partnerCode = null;
        boolean isSuccess = true;

        String contentType = req.getContentType();
        if (contentType != null && contentType.contains("application/json")) {
            try (BufferedReader reader = req.getReader()) {
                JsonObject json = JsonParser.parseReader(reader).getAsJsonObject();
                if (json.has("feeId")) feeId = json.get("feeId").getAsString();
                if (json.has("txCode")) txCode = json.get("txCode").getAsString();
                if (json.has("partnerCode")) partnerCode = json.get("partnerCode").getAsString();
                if (json.has("isSuccess")) isSuccess = json.get("isSuccess").getAsBoolean();
            } catch (Exception e) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Dữ liệu JSON không hợp lệ");
                return;
            }
        } else {
            feeId = req.getParameter("feeId");
            txCode = req.getParameter("txCode");
            partnerCode = req.getParameter("partnerCode");
            String successStr = req.getParameter("isSuccess");
            if (successStr != null) {
                isSuccess = Boolean.parseBoolean(successStr);
            }
        }

        if (feeId == null || feeId.trim().isEmpty()) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Mã khoản phí không được để trống");
            return;
        }

        if (txCode == null || txCode.trim().isEmpty()) {
            long now = System.currentTimeMillis();
            txCode = "GD" + now;
        }

        try {
            if ("/api/payment/confirm".equals(path)) {
                boolean ok = transactionDAO.processPayment(feeId.trim(), txCode.trim(), partnerCode, isSuccess);
                if (ok) {
                    Map<String, Object> data = new HashMap<>();
                    data.put("txCode", txCode);
                    data.put("feeId", feeId);
                    data.put("isSuccess", isSuccess);
                    JsonUtil.sendSuccess(resp, isSuccess ? "Thanh toán thành công" : "Giao dịch ghi nhận thất bại", data);
                } else {
                    JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể xử lý giao dịch");
                }
            } else if ("/api/payment/cancel".equals(path)) {
                boolean ok = transactionDAO.cancelPayment(feeId.trim(), txCode.trim());
                if (ok) {
                    JsonUtil.sendSuccess(resp, "Đã hủy giao dịch", null);
                } else {
                    JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Không thể hủy giao dịch");
                }
            } else {
                resp.sendError(HttpServletResponse.SC_NOT_FOUND);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            JsonUtil.sendError(resp, HttpServletResponse.SC_INTERNAL_SERVER_ERROR, "Lỗi cơ sở dữ liệu: " + e.getMessage());
        }
    }
}

