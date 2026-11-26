<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Tra cứu học phí"); request.setAttribute("pageKey","fees"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading">
    <div>
        <span class="eyebrow blue">TRA CỨU CÔNG NỢ</span>
        <h1 class="page-title">Tra cứu học phí &amp; phí dịch vụ</h1>
        <p class="muted">Theo dõi các khoản thu, hạn nộp và tình trạng thanh toán từ hệ thống cơ sở dữ liệu.</p>
    </div>
</div>
<div class="stats-grid two-stats">
    <article class="stat-card">
        <div class="stat-icon orange-bg">₫</div>
        <div>
            <small>Tổng nợ cần thanh toán</small>
            <strong id="feeTotal">0 ₫</strong>
            <span class="stat-foot">Chưa bao gồm khoản đã thanh toán</span>
        </div>
    </article>
    <article class="stat-card">
        <div class="stat-icon blue-bg">▤</div>
        <div>
            <small>Số khoản chưa thanh toán</small>
            <strong id="feeCount">0 khoản</strong>
            <span class="stat-foot">Dữ liệu thực từ hệ thống</span>
        </div>
    </article>
</div>
<section class="panel">
    <div class="panel-heading">
        <div>
            <h3>Danh sách khoản phí chưa thanh toán</h3>
            <p>Các khoản thu đang ghi nhận cho sinh viên</p>
        </div>
        <span class="count-badge" id="feeBadge">0 khoản cần nộp</span>
    </div>
    <div class="filter-row">
        <label>Học kỳ / đợt thu
            <select id="termFilter" onchange="renderFees()">
                <option value="all">Tất cả học kỳ / đợt thu</option>
            </select>
        </label>
        <button class="btn-reload" type="button" onclick="resetFeesFilter()" title="Đặt lại bộ lọc (Tất cả)" aria-label="Đặt lại bộ lọc">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.85.99 6.57 2.6L21 8"/>
                <path d="M21 3v5h-5"/>
            </svg>
        </button>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
                <tr>
                    <th>Mã khoản</th>
                    <th>Tên khoản phí</th>
                    <th>Học kỳ / đợt thu</th>
                    <th>Hạn nộp</th>
                    <th class="text-right">Số tiền</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody id="feeRows">
                <tr><td colspan="7" class="empty-cell">Đang tải dữ liệu từ máy chủ...</td></tr>
            </tbody>
        </table>
    </div>
</section>
<section class="info-strip">
    <span>ⓘ</span>
    <div>
        <b>Thông tin khoản thu</b>
        <p>Số tiền phải nộp do hệ thống quản lý quy định. Nếu thông tin khoản thu chưa chính xác, sinh viên có thể gửi yêu cầu hỗ trợ.</p>
    </div>
    <a href="support-student.jsp">Gửi yêu cầu hỗ trợ →</a>
</section>

<script>
let periodsLoaded = false;

async function renderFees() {
    const term = document.getElementById('termFilter').value;
    try {
        const res = await fetch('api/fees?status=CHUA_THANH_TOAN' + (term !== 'all' ? '&term=' + encodeURIComponent(term) : ''));
        const result = await res.json();
        if (!result.success) {
            document.getElementById('feeRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Lỗi tải dữ liệu: ' + escapeHtml(result.message) + '</td></tr>';
            return;
        }

        const data = result.data;
        const fees = data.fees || [];
        const stats = data.stats || {};
        const periods = data.periods || [];

        // Load periods into select dynamically from database
        if (periods.length) {
            const select = document.getElementById('termFilter');
            const currentVal = select.value;
            select.innerHTML = '<option value="all">Tất cả học kỳ / đợt thu</option>';
            periods.forEach(p => {
                const opt = document.createElement('option');
                opt.value = p.maDotThu;
                opt.textContent = p.tenDotThu;
                select.appendChild(opt);
            });
            if (currentVal && Array.from(select.options).some(o => o.value === currentVal)) {
                select.value = currentVal;
            }
            periodsLoaded = true;
        }

        // Update stats
        document.getElementById('feeTotal').textContent = vnd(stats.totalDebt || 0);
        document.getElementById('feeCount').textContent = (stats.unpaidCount || 0) + ' khoản';
        document.getElementById('feeBadge').textContent = fees.length + ' khoản cần nộp';

        // Render rows
        if (!fees.length) {
            document.getElementById('feeRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Không có khoản phí chưa thanh toán trong đợt thu đã chọn.</td></tr>';
            return;
        }

        document.getElementById('feeRows').innerHTML = fees.map(f => {
            return '<tr>' +
                '<td><code>#' + escapeHtml(f.maKhoanPhaiThu) + '</code></td>' +
                '<td><b>' + escapeHtml(f.tenKhoanPhaiThu) + '</b><small class="cell-sub">' + escapeHtml(f.tenLoaiPhi || 'Khoản thu') + '</small></td>' +
                '<td>' + escapeHtml(f.tenDotThu || '') + '</td>' +
                '<td>' + escapeHtml(f.hanThanhToan || '') + '</td>' +
                '<td class="text-right money">' + vnd(f.soTienPhaiNop) + '</td>' +
                '<td><span class="status status-pending">Chưa thanh toán</span></td>' +
                '<td><a class="btn btn-small btn-primary" href="choose-payment.jsp?fee=' + encodeURIComponent(f.maKhoanPhaiThu) + '">Chi tiết</a></td>' +
                '</tr>';
        }).join('');
    } catch (err) {
        console.error('Error loading fees:', err);
        document.getElementById('feeRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Lỗi kết nối máy chủ khi tải danh sách khoản phí.</td></tr>';
    }
}

function resetFeesFilter() {
    const filter = document.getElementById('termFilter');
    if (filter) filter.value = 'all';
    renderFees();
}

document.addEventListener('DOMContentLoaded', renderFees);
</script>
<%@ include file="/common/layout-bottom.jspf" %>
