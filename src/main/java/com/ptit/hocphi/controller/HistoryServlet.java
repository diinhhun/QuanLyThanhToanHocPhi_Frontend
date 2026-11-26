package com.ptit.hocphi.controller;

import com.ptit.hocphi.dao.ReceiptDAO;
import com.ptit.hocphi.dao.TransactionDAO;
import com.ptit.hocphi.model.PaymentTransaction;
import com.ptit.hocphi.model.Receipt;
import com.ptit.hocphi.model.User;
import com.ptit.hocphi.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.List;

@WebServlet(name = "HistoryServlet", urlPatterns = {"/api/history", "/api/receipt"})
public class HistoryServlet extends HttpServlet {
    private final TransactionDAO transactionDAO = new TransactionDAO();
    private final ReceiptDAO receiptDAO = new ReceiptDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
            return;
        }

        String path = req.getServletPath();

        if ("/api/history".equals(path)) {
            String term = req.getParameter("term");
            String status = req.getParameter("status");
            // Mặc định chỉ hiển thị các giao dịch đã thanh toán thành công
            if (status == null || status.trim().isEmpty() || "all".equalsIgnoreCase(status)) {
                status = "THANH_CONG";
            }
            List<PaymentTransaction> list = transactionDAO.getTransactionsByStudent(user.getMaNguoiDung(), term, status);
            JsonUtil.sendSuccess(resp, "OK", list);
        } else if ("/api/receipt".equals(path)) {
            String txCode = req.getParameter("txCode");
            String receiptNo = req.getParameter("receiptNo");

            Receipt receipt = null;
            if (txCode != null && !txCode.trim().isEmpty()) {
                receipt = receiptDAO.getReceiptByTransaction(txCode.trim());
            } else if (receiptNo != null && !receiptNo.trim().isEmpty()) {
                receipt = receiptDAO.getReceiptByNumber(receiptNo.trim());
            }

            if (receipt == null) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy biên lai hợp lệ");
                return;
            }
            JsonUtil.sendSuccess(resp, "OK", receipt);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

