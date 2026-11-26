<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Biên lai điện tử"); request.setAttribute("pageKey","receipt"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="receipt-toolbar no-print">
    <a class="btn btn-outline" href="history.jsp">← Quay lại</a>
    <div class="receipt-toolbar-actions">
        <button id="btnDownloadPdf" class="btn btn-primary" onclick="downloadReceiptPDF()">Tải file PDF</button>
    </div>
</div>
<article class="receipt-document" id="receiptPaper">
    <header class="receipt-document-head">
        <div class="receipt-institution">
            <div class="receipt-logo">PTIT</div>
            <div>
                <b>HỌC VIỆN CÔNG NGHỆ BƯU CHÍNH VIỄN THÔNG</b>
                <small>BỘ GIÁO DỤC VÀ ĐÀO TẠO</small>
            </div>
        </div>
        <div class="receipt-document-type">
            <b>BIÊN LAI</b>
            <span>ĐIỆN TỬ</span>
        </div>
    </header>
    <h1>BIÊN LAI THU HỌC PHÍ VÀ PHÍ DỊCH VỤ</h1>
    <p class="receipt-document-subtitle">BIÊN LAI ĐIỆN TỬ · HỌC PHÍ VÀ PHÍ DỊCH VỤ</p>

    <section class="receipt-section">
        <h2>1. THÔNG TIN ĐỢT THU &amp; THỜI GIAN THU</h2>
        <div class="receipt-row"><span>Tên đợt thu học phí:</span><b id="rTerm">—</b></div>
        <div class="receipt-row"><span>Thời gian thanh toán:</span><b id="rTime">—</b></div>
        <div class="receipt-row"><span>Số biên lai:</span><b id="rNumber">—</b></div>
        <div class="receipt-row"><span>Đơn vị phát hành:</span><b>Học viện Công nghệ Bưu chính Viễn thông</b></div>
    </section>

    <section class="receipt-section">
        <h2>2. THÔNG TIN NGƯỜI NỘP (SINH VIÊN)</h2>
        <div class="receipt-row"><span>Họ và tên người nộp:</span><b id="rStudentName">—</b></div>
        <div class="receipt-row"><span>Mã số sinh viên:</span><b id="rStudentCode">—</b></div>
        <div class="receipt-row"><span>Lớp sinh hoạt:</span><b id="rStudentClass">—</b></div>
        <div class="receipt-row"><span>Ngành học:</span><b id="rStudentMajor">—</b></div>
        <div class="receipt-row"><span>Email liên hệ:</span><b id="rStudentEmail">—</b></div>
        <div class="receipt-row"><span>Số điện thoại:</span><b id="rStudentPhone">—</b></div>
    </section>

    <section class="receipt-section">
        <h2>3. THÔNG TIN THANH TOÁN</h2>
        <div class="receipt-row"><span>Mã giao dịch:</span><b id="rCode">—</b></div>
        <div class="receipt-row"><span>Tên khoản thu đã thanh toán:</span><b id="rFee">—</b></div>
        <div class="receipt-row"><span>Phương thức thanh toán:</span><b id="rMethod">VietQR</b></div>
        <div class="receipt-row"><span>Trạng thái giao dịch:</span><b class="receipt-paid">Thành công</b></div>
    </section>

    <div class="receipt-grand-total">
        <span>TỔNG TIỀN ĐÃ NỘP:</span>
        <strong id="rAmount">—</strong>
    </div>

    <div class="receipt-document-foot">
        <div class="receipt-lookup">
            <div class="receipt-lookup-code" id="rLookupCode">—</div>
            <small>MÃ TRA CỨU</small>
        </div>
        <p><b>Biên lai điện tử hợp lệ</b><br>Dữ liệu biên lai được lưu trữ trực tuyến và tra cứu theo mã biên lai.</p>
        <div class="receipt-sign">
            <b>ĐẠI DIỆN ĐƠN VỊ THU</b>
            <div class="receipt-signature-mark">PTIT</div>
            <span>(Ký số điện tử)</span>
        </div>
    </div>
</article>

<script>
async function loadReceipt() {
    const params = new URLSearchParams(location.search);
    const txCode = params.get('txCode');
    const receiptNo = params.get('receiptNo');

    let url = 'api/receipt?';
    if (txCode) url += 'txCode=' + encodeURIComponent(txCode);
    else if (receiptNo) url += 'receiptNo=' + encodeURIComponent(receiptNo);
    else {
        showToast('Không tìm thấy thông tin biên lai.');
        location.replace('history.jsp');
        return;
    }

    try {
        const res = await fetch(url);
        const result = await res.json();
        if (!result.success || !result.data) {
            showToast('Không tìm thấy biên lai trong hệ thống.');
            location.replace('history.jsp');
            return;
        }

        const t = result.data;
        document.getElementById('rTerm').textContent = t.tenDotThu || '—';
        document.getElementById('rTime').textContent = t.thoiGianGiaoDich || '—';
        document.getElementById('rNumber').textContent = t.soBienLai || '—';
        document.getElementById('rCode').textContent = t.maGiaoDich || '—';
        document.getElementById('rFee').textContent = t.tenKhoanThu || '—';
        document.getElementById('rAmount').textContent = vnd(t.soTien);

        document.getElementById('rStudentName').textContent = t.hoTenSinhVien || '—';
        document.getElementById('rStudentCode').textContent = t.maSinhVien || '—';
        document.getElementById('rStudentClass').textContent = t.maLop || '—';
        document.getElementById('rStudentMajor').textContent = t.nganhHoc || '—';
        document.getElementById('rStudentEmail').textContent = t.email || '—';
        document.getElementById('rStudentPhone').textContent = t.soDienThoai || '—';

        document.getElementById('rMethod').textContent = t.phuongThuc || 'VietQR';
        document.getElementById('rLookupCode').textContent = t.lookupCode || ('TRC-' + String(t.maGiaoDich || '').replace(/[^0-9]/g,''));
    } catch (err) {
        console.error('Error loading receipt:', err);
        showToast('Lỗi khi tải thông tin biên lai từ máy chủ.');
    }
}

async function downloadReceiptPDF() {
    const btn = document.getElementById('btnDownloadPdf');
    const originalText = btn ? btn.innerHTML : 'Tải file PDF';
    if (btn) {
        btn.disabled = true;
        btn.textContent = 'Đang tạo PDF...';
    }

    try {
        const element = document.getElementById('receiptPaper');
        const receiptNo = (document.getElementById('rNumber').textContent || '').trim();
        const txCode = (document.getElementById('rCode').textContent || '').trim();
        const cleanNo = (receiptNo && receiptNo !== '—') ? receiptNo : (txCode || 'BienLai');
        const filename = 'BienLai_' + cleanNo.replace(/[^a-zA-Z0-9_-]/g, '_') + '.pdf';

        const opt = {
            margin: [8, 8, 8, 8],
            filename: filename,
            image: { type: 'jpeg', quality: 0.98 },
            html2canvas: { scale: 2, useCORS: true, letterRendering: true, backgroundColor: '#ffffff' },
            jsPDF: { unit: 'mm', format: 'a4', orientation: 'portrait' }
        };

        await html2pdf().set(opt).from(element).save();
    } catch (err) {
        console.error('Error exporting PDF:', err);
        showToast('Có lỗi xảy ra khi tạo file PDF.');
    } finally {
        if (btn) {
            btn.disabled = false;
            btn.innerHTML = originalText;
        }
    }
}

document.addEventListener('DOMContentLoaded', loadReceipt);
</script>
<script src="${pageContext.request.contextPath}/assets/js/html2pdf.bundle.min.js"></script>
<%@ include file="/common/layout-bottom.jspf" %>
