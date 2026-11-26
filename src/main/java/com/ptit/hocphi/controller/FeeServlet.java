package com.ptit.hocphi.controller;

import com.ptit.hocphi.dao.FeeDAO;
import com.ptit.hocphi.dao.TransactionDAO;
import com.ptit.hocphi.model.FeePayment;
import com.ptit.hocphi.model.FeePeriod;
import com.ptit.hocphi.model.PaymentTransaction;
import com.ptit.hocphi.model.User;
import com.ptit.hocphi.util.JsonUtil;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@WebServlet(name = "FeeServlet", urlPatterns = {"/api/fees", "/api/fees/periods", "/api/fees/detail"})
public class FeeServlet extends HttpServlet {
    private final FeeDAO feeDAO = new FeeDAO();
    private final TransactionDAO transactionDAO = new TransactionDAO();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws IOException {
        String path = req.getServletPath();
        HttpSession session = req.getSession(false);
        User user = (session != null) ? (User) session.getAttribute("currentUser") : null;

        if (user == null) {
            JsonUtil.sendError(resp, HttpServletResponse.SC_UNAUTHORIZED, "Chưa đăng nhập");
            return;
        }

        if ("/api/fees".equals(path)) {
            String term = req.getParameter("term");
            String status = req.getParameter("status"); // default null or 'CHUA_THANH_TOAN'

            List<FeePayment> fees = feeDAO.getFeesByStudent(user.getMaNguoiDung(), term, status);
            Map<String, Object> stats = feeDAO.getFeeStats(user.getMaNguoiDung());
            List<FeePeriod> periods = feeDAO.getAllPeriods();

            Map<String, Object> result = new HashMap<>();
            result.put("fees", fees);
            result.put("stats", stats);
            result.put("periods", periods);

            JsonUtil.sendSuccess(resp, "OK", result);
        } else if ("/api/fees/periods".equals(path)) {
            List<FeePeriod> periods = feeDAO.getAllPeriods();
            JsonUtil.sendSuccess(resp, "OK", periods);
        } else if ("/api/fees/detail".equals(path)) {
            String feeId = req.getParameter("fee");
            if (feeId == null || feeId.trim().isEmpty()) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_BAD_REQUEST, "Thiếu mã khoản phí");
                return;
            }
            FeePayment fee = feeDAO.getFeeById(feeId.trim());
            if (fee == null) {
                JsonUtil.sendError(resp, HttpServletResponse.SC_NOT_FOUND, "Không tìm thấy khoản phí");
                return;
            }
            List<PaymentTransaction> txs = transactionDAO.getTransactionsByFee(feeId.trim());
            Map<String, Object> map = new HashMap<>();
            map.put("maKhoanPhaiThu", fee.getMaKhoanPhaiThu());
            map.put("tenKhoanPhaiThu", fee.getTenKhoanPhaiThu());
            map.put("maNguoiDung", fee.getMaNguoiDung());
            map.put("hoTenSinhVien", fee.getHoTenSinhVien());
            map.put("maLop", fee.getMaLop());
            map.put("nganhHoc", fee.getNganhHoc());
            map.put("maLoaiPhi", fee.getMaLoaiPhi());
            map.put("tenLoaiPhi", fee.getTenLoaiPhi());
            map.put("maDotThu", fee.getMaDotThu());
            map.put("tenDotThu", fee.getTenDotThu());
            map.put("soTienPhaiNop", fee.getSoTienPhaiNop());
            map.put("trangThaiThanhToan", fee.getTrangThaiThanhToan());
            map.put("hanThanhToan", fee.getHanThanhToan());
            map.put("transactions", txs);

            JsonUtil.sendSuccess(resp, "OK", map);
        } else {
            resp.sendError(HttpServletResponse.SC_NOT_FOUND);
        }
    }
}

