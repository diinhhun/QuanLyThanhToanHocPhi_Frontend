<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Thanh toán qua VietQR"); request.setAttribute("pageKey","payment-gateway"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading gateway-page-heading">
  <div>
    <span class="eyebrow blue">CỔNG THANH TOÁN TRỰC TUYẾN</span>
    <h1 class="page-title">Thanh toán qua VietQR</h1>
    <p class="muted">Quét mã QR bằng ứng dụng ngân hàng hoặc xác nhận kết quả thanh toán.</p>
  </div>
  <a class="btn btn-outline" id="gatewayBackBtn" href="choose-payment.jsp">Quay lại</a>
</div>

<div class="vietqr-centered-wrap">
  <section class="vietqr-centered-card" aria-label="Thông tin thanh toán VietQR">
    <div class="vietqr-qr-placeholder vietqr-centered-qr" aria-label="Khu vực mã QR" style="padding:15px;text-align:center;">
      <div style="font-size:36px;margin-bottom:8px;">💳</div>
      <b style="font-size:14px;color:var(--ink);">Cổng kết nối VietQR / VNPAY</b>
      <span style="font-size:11px;color:var(--muted);margin-top:4px;">Quét mã hoặc chọn thao tác xác nhận giao dịch bên dưới</span>
    </div>

    <div class="vietqr-centered-info">
      <div class="vietqr-info-row"><span>Ngân hàng thụ hưởng</span><b>Vietcombank</b></div>
      <div class="vietqr-info-row"><span>Số tài khoản</span><b>012345678999</b></div>
      <div class="vietqr-info-row"><span>Chủ tài khoản</span><b>HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG</b></div>
      <div class="vietqr-info-divider"></div>
      <div class="vietqr-info-row"><span>Họ và tên sinh viên</span><b id="gatewayStudentName">—</b></div>
      <div class="vietqr-info-row"><span>Mã sinh viên</span><b id="gatewayStudentCode">—</b></div>
      <div class="vietqr-info-row"><span>Khoản thu</span><b id="gatewayFeeName">—</b></div>
      <div class="vietqr-info-row"><span>Mã giao dịch khởi tạo</span><b id="gatewayTransactionCode">—</b></div>
      <div class="vietqr-info-row"><span>Số tiền thanh toán</span><b class="vietqr-centered-amount" id="gatewayAmount">0 ₫</b></div>
    </div>

    <div class="vietqr-centered-actions" style="display:flex;flex-direction:column;gap:9px;margin-top:16px;">
      <button class="btn btn-primary" type="button" id="confirmSuccessBtn" style="background:#13865d;border-color:#13865d;padding:12px;">
        ✓ XÁC NHẬN THANH TOÁN THÀNH CÔNG
      </button>
      <div style="display:flex;gap:10px;">
        <button class="btn btn-outline" type="button" id="confirmFailBtn" style="flex:1;color:#b84242;border-color:#f0c0c0;">
          ✕ Mô phỏng thanh toán thất bại
        </button>
        <button class="btn btn-outline" type="button" id="cancelGatewayBtn" style="flex:1;">
          Hủy bỏ
        </button>
      </div>
    </div>
  </section>
</div>

<script>
let feeData = null;
let txCode = '';

async function initGateway() {
    const feeId = new URLSearchParams(location.search).get('fee');
    if (!feeId) {
        showToast('Thiếu mã khoản phí.');
        location.replace('fees.jsp');
        return;
    }

    try {
        const res = await fetch('api/fees/detail?fee=' + encodeURIComponent(feeId));
        const result = await res.json();
        if (!result.success || !result.data) {
            showToast('Không tìm thấy khoản phí.');
            location.replace('fees.jsp');
            return;
        }

        feeData = result.data;
        document.getElementById('gatewayBackBtn').href = 'choose-payment.jsp?fee=' + encodeURIComponent(feeData.maKhoanPhaiThu);

        // Generate unique transaction code
        const now = new Date();
        const stamp = now.getFullYear() +
            String(now.getMonth() + 1).padStart(2, '0') +
            String(now.getDate()).padStart(2, '0') +
            String(now.getHours()).padStart(2, '0') +
            String(now.getMinutes()).padStart(2, '0') +
            String(now.getSeconds()).padStart(2, '0');
        txCode = 'GD' + stamp;

        document.getElementById('gatewayStudentName').textContent = feeData.hoTenSinhVien || '—';
        document.getElementById('gatewayStudentCode').textContent = feeData.maNguoiDung || '—';
        document.getElementById('gatewayFeeName').textContent = feeData.tenKhoanPhaiThu;
        document.getElementById('gatewayTransactionCode').textContent = txCode;
        document.getElementById('gatewayAmount').textContent = vnd(feeData.soTienPhaiNop);

        function setGatewayButtonsDisabled(disabled) {
            ['confirmSuccessBtn', 'confirmFailBtn', 'cancelGatewayBtn'].forEach(id => {
                const el = document.getElementById(id);
                if (el) el.disabled = disabled;
            });
        }

        // Button: Confirm Success
        document.getElementById('confirmSuccessBtn').addEventListener('click', async () => {
            const btn = document.getElementById('confirmSuccessBtn');
            setGatewayButtonsDisabled(true);
            btn.textContent = 'Đang xử lý giao dịch...';

            try {
                const payRes = await fetch('api/payment/confirm', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        feeId: feeData.maKhoanPhaiThu,
                        txCode: txCode,
                        partnerCode: 'VNPAY_' + Date.now(),
                        isSuccess: true
                    })
                });
                const payResult = await payRes.json();
                if (payResult.success) {
                    showToast('✓ Thanh toán thành công!', 2000);
                    setTimeout(() => {
                        location.href = 'choose-payment.jsp?fee=' + encodeURIComponent(feeData.maKhoanPhaiThu);
                    }, 2000);
                } else {
                    showToast('✕ Thanh toán thất bại: ' + (payResult.message || 'Không thể ghi nhận thanh toán'), 2000);
                    setGatewayButtonsDisabled(false);
                    btn.textContent = '✓ XÁC NHẬN THANH TOÁN THÀNH CÔNG';
                }
            } catch (err) {
                console.error(err);
                showToast('✕ Lỗi kết nối máy chủ, thanh toán chưa được ghi nhận.', 2000);
                setGatewayButtonsDisabled(false);
                btn.textContent = '✓ XÁC NHẬN THANH TOÁN THÀNH CÔNG';
            }
        });

        // Button: Simulate Failure
        document.getElementById('confirmFailBtn').addEventListener('click', async () => {
            if (!confirm('Bạn có chắc muốn mô phỏng giao dịch thất bại?')) return;
            setGatewayButtonsDisabled(true);
            try {
                const payRes = await fetch('api/payment/confirm', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        feeId: feeData.maKhoanPhaiThu,
                        txCode: txCode,
                        partnerCode: 'MOMO_ERR_' + Date.now(),
                        isSuccess: false
                    })
                });
                const payResult = await payRes.json();
                if (payResult.success) {
                    showToast('✕ Thanh toán thất bại! Đã ghi nhận giao dịch thất bại.', 2000);
                } else {
                    showToast('✕ Thanh toán thất bại: ' + (payResult.message || 'Không thể ghi nhận giao dịch'), 2000);
                }
                setTimeout(() => {
                    location.href = 'choose-payment.jsp?fee=' + encodeURIComponent(feeData.maKhoanPhaiThu);
                }, 2000);
            } catch (err) {
                console.error(err);
                showToast('✕ Lỗi kết nối máy chủ.', 2000);
                setGatewayButtonsDisabled(false);
            }
        });

        // Button: Cancel
        document.getElementById('cancelGatewayBtn').addEventListener('click', async () => {
            setGatewayButtonsDisabled(true);
            try {
                await fetch('api/payment/cancel', {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({
                        feeId: feeData.maKhoanPhaiThu,
                        txCode: txCode
                    })
                });
            } catch (_) {}
            showToast('Đã hủy giao dịch thanh toán.', 2000);
            setTimeout(() => {
                location.href = 'choose-payment.jsp?fee=' + encodeURIComponent(feeData.maKhoanPhaiThu);
            }, 2000);
        });

    } catch (err) {
        console.error('Error init gateway:', err);
        showToast('Lỗi kết nối khi khởi tạo cổng thanh toán.');
    }
}

document.addEventListener('DOMContentLoaded', initGateway);
</script>
<%@ include file="/common/layout-bottom.jspf" %>
