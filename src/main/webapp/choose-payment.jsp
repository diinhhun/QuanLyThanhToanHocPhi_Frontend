<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Chọn khoản thanh toán"); request.setAttribute("pageKey","choose-payment"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading choose-payment-heading">
    <div>
        <span class="eyebrow blue">CHỌN KHOẢN PHÍ</span>
        <h1 class="page-title">Thanh toán trực tuyến</h1>
        <p class="muted">Kiểm tra thông tin khoản thu trước khi chuyển sang cổng thanh toán.</p>
    </div>
    <a class="btn btn-outline" href="fees.jsp">Quay lại</a>
</div>

<section class="panel choose-student-panel">
    <div class="panel-heading">
        <div>
            <h3>Thông tin sinh viên</h3>
            <p>Người thực hiện thanh toán</p>
        </div>
    </div>
    <div class="choose-student-grid">
        <div><small>Họ và tên</small><b id="chooseStudentName">—</b></div>
        <div><small>Mã sinh viên</small><b id="chooseStudentCode">—</b></div>
        <div><small>Lớp sinh hoạt</small><b id="chooseStudentClass">—</b></div>
        <div><small>Khoa / Ngành</small><b id="chooseStudentMajor">—</b></div>
    </div>
</section>

<section class="panel choose-fee-panel">
    <div class="panel-heading">
        <div>
            <h3>Chi tiết khoản phí cần thanh toán</h3>
            <p>Thông tin ghi nhận từ cơ sở dữ liệu hệ thống</p>
        </div>
    </div>
    <div class="choose-fee-item">
        <span class="choose-fee-radio">●</span>
        <div class="choose-fee-description">
            <b id="chooseFeeName">Đang tải thông tin...</b>
            <small>Mã khoản: <span id="chooseFeeCode">—</span> · <span id="chooseFeeType">—</span> · <span id="chooseFeeTerm">—</span></small>
            <small>Hạn thanh toán: <span id="chooseFeeDue">—</span></small>
            <small>Trạng thái: <span id="chooseFeeStatus" class="status status-pending">Chưa thanh toán</span></small>
        </div>
        <div class="choose-fee-amount">
            <small>Số tiền phải nộp</small>
            <b id="chooseFeeAmount">0 ₫</b>
        </div>
    </div>
    <div class="choose-total-row">
        <span>Tổng tiền thanh toán</span>
        <b id="chooseTotalAmount">0 ₫</b>
    </div>

    <!-- Trạng thái giao dịch -->
    <div style="margin-top:20px;border-top:1px solid #e4eaf3;padding-top:18px;">
        <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:12px;">
            <b style="font-size:13px;color:#17345f;">Trạng thái giao dịch</b>
            <span class="count-badge" id="chooseTxCount">0 lần thanh toán</span>
        </div>
        <div id="chooseTxList">
            <p style="color:#71819b;font-size:12px;margin:8px 0;">Chưa có lần thanh toán nào. Bấm nút phía dưới để bắt đầu quét mã VietQR.</p>
        </div>
    </div>

    <div class="choose-payment-actions" id="chooseActions">
        <a class="btn btn-outline" href="fees.jsp">Đóng</a>
        <button class="btn btn-primary" id="continuePaymentBtn" type="button">Tiếp tục thanh toán</button>
    </div>
</section>

<script>
let currentFee = null;

function formatTxTime(dtStr) {
    if (!dtStr) return '';
    try {
        const d = new Date(dtStr.replace(/-/g, '/'));
        if (isNaN(d.getTime())) return dtStr;
        const hh = String(d.getHours()).padStart(2, '0');
        const mm = String(d.getMinutes()).padStart(2, '0');
        const dd = String(d.getDate()).padStart(2, '0');
        const mo = String(d.getMonth() + 1).padStart(2, '0');
        const yyyy = d.getFullYear();
        return hh + ':' + mm + ' ' + dd + '/' + mo + '/' + yyyy;
    } catch (_) {
        return dtStr;
    }
}

function formatDueDate(dStr) {
    if (!dStr) return '';
    return dStr.split(' ')[0];
}

async function loadFeeDetail() {
    const feeId = new URLSearchParams(location.search).get('fee');
    if (!feeId) {
        showToast('Không xác định được khoản phí cần thanh toán.');
        location.replace('fees.jsp');
        return;
    }

    try {
        const res = await fetch('api/fees/detail?fee=' + encodeURIComponent(feeId));
        const result = await res.json();
        if (!result.success || !result.data) {
            showToast('Không tìm thấy thông tin khoản phí.');
            location.replace('fees.jsp');
            return;
        }

        currentFee = result.data;

        // Student details
        document.getElementById('chooseStudentName').textContent = currentFee.hoTenSinhVien || '—';
        document.getElementById('chooseStudentCode').textContent = currentFee.maNguoiDung || '—';
        document.getElementById('chooseStudentClass').textContent = currentFee.maLop || '—';
        document.getElementById('chooseStudentMajor').textContent = currentFee.nganhHoc || '—';

        // Fee details
        document.getElementById('chooseFeeName').textContent = currentFee.tenKhoanPhaiThu;
        document.getElementById('chooseFeeCode').textContent = currentFee.maKhoanPhaiThu;
        document.getElementById('chooseFeeType').textContent = currentFee.tenLoaiPhi || 'Khoản thu';
        document.getElementById('chooseFeeTerm').textContent = currentFee.tenDotThu || '';
        document.getElementById('chooseFeeDue').textContent = formatDueDate(currentFee.hanThanhToan);
        document.getElementById('chooseFeeAmount').textContent = vnd(currentFee.soTienPhaiNop);
        document.getElementById('chooseTotalAmount').textContent = vnd(currentFee.soTienPhaiNop);

        const isPaid = (currentFee.trangThaiThanhToan === 'DA_THANH_TOAN');
        const feeStatusElem = document.getElementById('chooseFeeStatus');
        if (isPaid) {
            feeStatusElem.className = 'status status-success';
            feeStatusElem.textContent = '• Đã thanh toán';
        } else {
            feeStatusElem.className = 'status status-pending';
            feeStatusElem.textContent = '• Chưa thanh toán';
        }

        // Render transactions
        const txList = currentFee.transactions || [];
        const txCountElem = document.getElementById('chooseTxCount');
        const txListElem = document.getElementById('chooseTxList');
        const continueBtn = document.getElementById('continuePaymentBtn');

        txCountElem.textContent = txList.length + ' lần thanh toán';

        if (txList.length === 0) {
            txListElem.innerHTML = '<p style="color:#71819b;font-size:12px;margin:8px 0;">Chưa có lần thanh toán nào. Bấm nút phía dưới để bắt đầu quét mã VietQR.</p>';
            continueBtn.textContent = 'Tiếp tục thanh toán';
            continueBtn.className = 'btn btn-primary';
            continueBtn.style.display = 'inline-flex';
            continueBtn.onclick = () => {
                location.href = 'payment-gateway.jsp?fee=' + encodeURIComponent(currentFee.maKhoanPhaiThu);
            };
        } else {
            let html = '';
            let latestSuccessTx = null;
            txList.forEach((tx, idx) => {
                let statusClass = 'status-pending';
                let statusText = 'Đang xử lý';
                let reason = 'Đang chờ xử lý cổng thanh toán';

                if (tx.trangThaiGiaoDich === 'THANH_CONG') {
                    statusClass = 'status-success';
                    statusText = 'Thành công';
                    reason = 'Thanh toán qua VietQR thành công';
                    latestSuccessTx = tx.maGiaoDich;
                } else if (tx.trangThaiGiaoDich === 'THAT_BAI') {
                    statusClass = 'status-danger';
                    statusText = 'Thất bại';
                    reason = 'Ngân hàng từ chối giao dịch';
                } else if (tx.trangThaiGiaoDich === 'DA_HUY') {
                    statusClass = 'status-pending';
                    statusText = 'Đã hủy';
                    reason = 'Sinh viên hủy thanh toán';
                }

                const timeStr = formatTxTime(tx.thoiGianGiaoDich);

                html += '<div style="display:flex;justify-content:space-between;align-items:flex-start;padding:12px 14px;background:#f8faff;border:1px solid #e5ecf5;border-radius:10px;margin-bottom:8px;">' +
                    '<div>' +
                        '<b style="font-size:12px;color:#17345f;">Lần ' + (idx + 1) + ' · ' + tx.maGiaoDich + '</b>' +
                        '<div style="font-size:11px;color:#71819b;margin-top:2px;">' + timeStr + '</div>' +
                        '<div style="font-size:11px;color:#4a5568;margin-top:3px;">Lý do: ' + reason + '</div>' +
                    '</div>' +
                    '<span class="status ' + statusClass + '">• ' + statusText + '</span>' +
                '</div>';
            });
            txListElem.innerHTML = html;

            if (isPaid) {
                if (latestSuccessTx) {
                    continueBtn.textContent = 'Xem biên lai';
                    continueBtn.className = 'btn btn-success';
                    continueBtn.style.display = 'inline-flex';
                    continueBtn.onclick = () => {
                        location.href = 'receipt.jsp?txCode=' + encodeURIComponent(latestSuccessTx);
                    };
                } else {
                    continueBtn.style.display = 'none';
                }
            } else {
                continueBtn.textContent = 'Thanh toán lại ' + vnd(currentFee.soTienPhaiNop);
                continueBtn.className = 'btn btn-primary';
                continueBtn.style.display = 'inline-flex';
                continueBtn.onclick = () => {
                    location.href = 'payment-gateway.jsp?fee=' + encodeURIComponent(currentFee.maKhoanPhaiThu);
                };
            }
        }

        const pendingToast = sessionStorage.getItem('paymentResultToast');
        if (pendingToast) {
            sessionStorage.removeItem('paymentResultToast');
            showToast(pendingToast, 2000);
        }
    } catch (err) {
        console.error('Error loading fee detail:', err);
        showToast('Lỗi kết nối khi tải chi tiết khoản thu.');
    }
}

document.addEventListener('DOMContentLoaded', loadFeeDetail);
</script>
<%@ include file="/common/layout-bottom.jspf" %>
