<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Lịch sử & Biên lai"); request.setAttribute("pageKey","history"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading">
    <div>
        <span class="eyebrow blue">TÀI KHOẢN SINH VIÊN</span>
        <h1 class="page-title">Lịch sử &amp; Biên lai</h1>
        <p class="muted">Theo dõi các giao dịch đã thanh toán thành công và xem biên lai điện tử lưu trữ trên hệ thống.</p>
    </div>
</div>
<section class="panel">
    <div class="filter-row">
        <label>Học kỳ / đợt thu
            <select id="historyFilter" onchange="renderHistory()">
                <option value="all">Tất cả học kỳ / đợt thu</option>
            </select>
        </label>
        <button class="btn-reload" type="button" onclick="resetHistoryFilter()" title="Đặt lại bộ lọc (Tất cả)" aria-label="Đặt lại bộ lọc">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.85.99 6.57 2.6L21 8"/>
                <path d="M21 3v5h-5"/>
            </svg>
        </button>
    </div>
    <div class="panel-heading">
        <div>
            <h3>Danh sách giao dịch thành công</h3>
            <p>Dữ liệu giao dịch chính thức được lưu trong cơ sở dữ liệu</p>
        </div>
        <span class="count-badge" id="historyCount">0 giao dịch</span>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
                <tr>
                    <th>Mã giao dịch</th>
                    <th>Tên khoản thu</th>
                    <th>Thời gian</th>
                    <th>Phương thức</th>
                    <th class="text-right">Số tiền</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody id="historyRows">
                <tr><td colspan="7" class="empty-cell">Đang tải lịch sử giao dịch...</td></tr>
            </tbody>
        </table>
    </div>
</section>

<script>
let periodsLoaded = false;

async function loadPeriods() {
    try {
        const res = await fetch('api/fees/periods');
        const result = await res.json();
        if (result.success && result.data) {
            const select = document.getElementById('historyFilter');
            const currentVal = select.value;
            select.innerHTML = '<option value="all">Tất cả học kỳ / đợt thu</option>';
            result.data.forEach(p => {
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
    } catch (_) {}
}

async function renderHistory() {
    await loadPeriods();
    const term = document.getElementById('historyFilter').value;
    try {
        const url = 'api/history' + (term !== 'all' ? '?term=' + encodeURIComponent(term) : '');
        const res = await fetch(url);
        const result = await res.json();

        if (!result.success) {
            document.getElementById('historyRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Lỗi tải dữ liệu: ' + escapeHtml(result.message) + '</td></tr>';
            return;
        }

        const list = result.data || [];
        document.getElementById('historyCount').textContent = list.length + ' giao dịch';

        if (!list.length) {
            document.getElementById('historyRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Bạn chưa có giao dịch thanh toán thành công nào trong đợt thu đã chọn.</td></tr>';
            return;
        }

        document.getElementById('historyRows').innerHTML = list.map(t => {
            const isSuccess = t.trangThaiGiaoDich === 'THANH_CONG';
            const statusLabel = isSuccess ? 'Thành công' : (t.trangThaiGiaoDich === 'DA_HUY' ? 'Đã hủy' : 'Thất bại');
            const statusClass = isSuccess ? 'status-paid' : 'status-failed';
            const actionBtn = isSuccess
                ? '<a class="btn btn-small btn-primary" href="receipt.jsp?txCode=' + encodeURIComponent(t.maGiaoDich) + '">Xem biên lai</a>'
                : '<a class="btn btn-small btn-outline" href="support-student.jsp?txCode=' + encodeURIComponent(t.maGiaoDich) + '">Gửi hỗ trợ</a>';

            return '<tr>' +
                '<td><code>' + escapeHtml(t.maGiaoDich) + '</code></td>' +
                '<td><b>' + escapeHtml(t.tenKhoanThu) + '</b><small class="cell-sub">' + escapeHtml(t.tenDotThu || '') + '</small></td>' +
                '<td>' + escapeHtml(t.thoiGianGiaoDich || '') + '</td>' +
                '<td>VietQR</td>' +
                '<td class="text-right money">' + vnd(t.soTien) + '</td>' +
                '<td><span class="status ' + statusClass + '">' + statusLabel + '</span></td>' +
                '<td>' + actionBtn + '</td>' +
                '</tr>';
        }).join('');
    } catch (err) {
        console.error('Error loading history:', err);
        document.getElementById('historyRows').innerHTML = '<tr><td colspan="7" class="empty-cell">Lỗi kết nối khi tải lịch sử giao dịch.</td></tr>';
    }
}

function resetHistoryFilter() {
    const filter = document.getElementById('historyFilter');
    if (filter) filter.value = 'all';
    renderHistory();
}

document.addEventListener('DOMContentLoaded', renderHistory);
</script>
<%@ include file="/common/layout-bottom.jspf" %>
