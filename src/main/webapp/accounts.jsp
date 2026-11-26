<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Quản lý tài khoản"); request.setAttribute("pageKey","accounts"); request.setAttribute("requiredRole","admin"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading">
    <div>
        <span class="eyebrow blue">QUẢN TRỊ NGƯỜI DÙNG</span>
        <h1 class="page-title">Quản lý tài khoản</h1>
        <p class="muted">Quản lý thông tin và trạng thái tài khoản người dùng lưu trong cơ sở dữ liệu.</p>
    </div>
    <button class="btn btn-primary" onclick="openAccountModal()">＋ Thêm nhân viên hỗ trợ</button>
</div>
<section class="panel">
    <div class="filter-row">
        <label class="search-field">Tìm kiếm
            <input id="accountSearch" placeholder="Mã người dùng, tên đăng nhập hoặc họ tên..." oninput="renderAccounts()">
        </label>
        <label>Vai trò
            <select id="roleFilter" onchange="renderAccounts()">
                <option value="all">Tất cả vai trò</option>
                <option value="staff">Bộ phận hỗ trợ</option>
                <option value="student">Sinh viên</option>
            </select>
        </label>
        <button class="btn-reload" type="button" onclick="resetAccountFilter()" title="Đặt lại bộ lọc" aria-label="Đặt lại bộ lọc">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.2" stroke-linecap="round" stroke-linejoin="round">
                <path d="M21 12a9 9 0 1 1-9-9c2.52 0 4.85.99 6.57 2.6L21 8"/>
                <path d="M21 3v5h-5"/>
            </svg>
        </button>
    </div>
    <div class="panel-heading">
        <div>
            <h3>Danh sách người dùng trong hệ thống</h3>
            <p>Thông tin người dùng và trạng thái tài khoản từ CSDL</p>
        </div>
        <span class="count-badge" id="accountCount">0 tài khoản</span>
    </div>
    <div class="table-wrap">
        <table>
            <thead>
                <tr>
                    <th>Mã người dùng</th>
                    <th>Họ và tên</th>
                    <th>Vai trò</th>
                    <th>Trạng thái</th>
                    <th>Thao tác</th>
                </tr>
            </thead>
            <tbody id="accountRows">
                <tr><td colspan="5" class="empty-cell">Đang tải danh sách tài khoản...</td></tr>
            </tbody>
        </table>
    </div>
</section>

<!-- Modal Thêm/Xem Tài Khoản -->
<div class="modal-backdrop" id="accountModal">
  <div class="modal-card">
    <div class="modal-head">
      <div>
        <span class="eyebrow blue">QUẢN TRỊ TÀI KHOẢN</span>
        <h3 id="accountModalTitle">Thêm người dùng mới</h3>
      </div>
      <button type="button" class="icon-btn" onclick="closeAccountModal()">×</button>
    </div>
    <form id="accountForm">
      <input type="hidden" id="accountEditId">

      <label for="accountId" id="accountIdLabel">Mã nhân viên *</label>
      <input id="accountId" required placeholder="CB002">

      <label for="accountUsername">Tên đăng nhập *</label>
      <input id="accountUsername" required placeholder="Tên đăng nhập">

      <div id="accountPasswordGroup">
        <label for="accountPassword">Mật khẩu *</label>
        <input id="accountPassword" type="password" placeholder="Tạo mật khẩu đăng nhập" minlength="6" autocomplete="new-password">
      </div>

      <label for="accountName">Họ và tên *</label>
      <input id="accountName" required placeholder="Họ tên nhân viên">

      <label for="accountEmail">Email *</label>
      <input id="accountEmail" type="email" required placeholder="Địa chỉ email">

      <label for="accountPhone">Số điện thoại *</label>
      <input id="accountPhone" type="tel" required placeholder="Số điện thoại">

      <div id="accountRoleGroup">
        <label>Vai trò</label>
        <input value="Bộ phận hỗ trợ" readonly>
      </div>

      <div id="accountViewExtra" style="display:none">
        <label for="accountClass">Mã lớp</label>
        <input id="accountClass" readonly>
        <label for="accountMajor">Ngành học</label>
        <input id="accountMajor" readonly>
      </div>

      <div class="action-row end">
        <button type="button" class="btn btn-outline" onclick="closeAccountModal()">Đóng</button>
        <button type="submit" class="btn btn-primary" id="accountSubmitButton">Lưu người dùng</button>
      </div>
    </form>
  </div>
</div>

<!-- Modal Xác Nhận -->
<div class="modal-backdrop" id="accountConfirmModal">
  <div class="modal-card account-confirm-card">
    <div class="modal-head">
      <div><span class="eyebrow blue">XÁC NHẬN THAO TÁC</span><h3 id="accountConfirmTitle">Xác nhận</h3></div>
    </div>
    <p id="accountConfirmMessage" class="muted">Bạn có chắc chắn muốn thực hiện thao tác này không?</p>
    <div class="action-row end">
      <button type="button" class="btn btn-outline" id="accountConfirmCancel">Hủy</button>
      <button type="button" class="btn btn-primary" id="accountConfirmOk">OK</button>
    </div>
  </div>
</div>

<script>
let allAccounts = [];

async function fetchAccounts() {
  try {
    const res = await fetch('api/admin/accounts');
    const result = await res.json();
    if (result.success && result.data) {
      allAccounts = result.data;
      renderAccounts();
    } else {
      showToast('Lỗi: ' + (result.message || 'Không thể tải danh sách tài khoản'));
    }
  } catch (err) {
    console.error('Error fetching accounts:', err);
    showToast('Lỗi kết nối khi tải danh sách người dùng');
  }
}

function roleLabel(role) {
  return role === 'admin' ? 'Quản trị viên' : role === 'staff' ? 'Bộ phận hỗ trợ' : 'Sinh viên';
}

function renderAccounts() {
  const q = document.getElementById('accountSearch').value.toLowerCase().trim();
  const role = document.getElementById('roleFilter').value;
  const accounts = allAccounts.filter(x =>
    x.role !== 'admin' &&
    (role === 'all' || x.role === role) &&
    [x.id, x.username, x.name, x.className, x.email, x.phone].some(v => String(v || '').toLowerCase().includes(q))
  );

  document.getElementById('accountCount').textContent = accounts.length + ' tài khoản';

  const rows = accounts.map(function (x) {
    const isActive = x.status === 'active';
    const statusText = isActive ? 'Hoạt động' : 'Bị khóa';
    const toggleText = isActive ? 'Khóa' : 'Mở khóa';
    const toggleClass = isActive ? 'btn-danger-light' : 'btn-success-light';

    return '<tr>' +
      '<td><code>#' + escapeHtml(x.id) + '</code></td>' +
      '<td>' + escapeHtml(x.name) + '</td>' +
      '<td><span class="role-label">' + roleLabel(x.role) + '</span></td>' +
      '<td><span class="status ' + (isActive ? 'status-success' : 'status-danger') + '">' + statusText + '</span></td>' +
      '<td><div class="table-actions">' +
        '<button type="button" class="btn btn-small btn-outline js-view-account" data-account-id="' + escapeHtml(x.id) + '">Xem</button>' +
        '<button type="button" class="btn btn-small ' + toggleClass + ' js-toggle-account" data-account-id="' + escapeHtml(x.id) + '">' + toggleText + '</button>' +
      '</div></td>' +
    '</tr>';
  });

  document.getElementById('accountRows').innerHTML = rows.length
    ? rows.join('')
    : '<tr><td colspan="5" class="empty-cell">Không tìm thấy người dùng phù hợp.</td></tr>';

  document.querySelectorAll('.js-view-account').forEach(function (button) {
    button.addEventListener('click', function () { viewAccount(button.getAttribute('data-account-id')); });
  });
  document.querySelectorAll('.js-toggle-account').forEach(function (button) {
    button.addEventListener('click', function () { toggleAccount(button.getAttribute('data-account-id')); });
  });
}

function resetAccountFilter() {
  const search = document.getElementById('accountSearch');
  const role = document.getElementById('roleFilter');
  if (search) search.value = '';
  if (role) role.value = 'all';
  fetchAccounts();
}

let accountConfirmCallback = null;
function askAccountConfirmation(message, callback) {
  document.getElementById('accountConfirmMessage').textContent = message;
  accountConfirmCallback = callback;
  document.getElementById('accountConfirmModal').classList.add('show');
}
function closeAccountConfirmation(confirmed) {
  document.getElementById('accountConfirmModal').classList.remove('show');
  const callback = accountConfirmCallback;
  accountConfirmCallback = null;
  if (confirmed && callback) callback();
}
document.getElementById('accountConfirmCancel').addEventListener('click', () => closeAccountConfirmation(false));
document.getElementById('accountConfirmOk').addEventListener('click', () => closeAccountConfirmation(true));

function setAccountViewMode(isView) {
  ['accountId','accountUsername','accountName','accountEmail','accountPhone','accountPassword','accountClass','accountMajor'].forEach(id => {
    const el = document.getElementById(id);
    if (el) {
      el.readOnly = isView;
      el.disabled = isView;
    }
  });
  document.getElementById('accountPasswordGroup').style.display = isView ? 'none' : 'block';
  document.getElementById('accountViewExtra').style.display = isView ? 'block' : 'none';
  document.getElementById('accountSubmitButton').style.display = isView ? 'none' : 'inline-flex';
}

function openAccountModal() {
  document.getElementById('accountForm').reset();
  document.getElementById('accountEditId').value = '';
  ['accountId','accountUsername','accountName','accountEmail','accountPhone','accountPassword','accountClass','accountMajor'].forEach(id => {
    const el = document.getElementById(id);
    if (el) {
      el.readOnly = false;
      el.disabled = false;
    }
  });
  document.getElementById('accountPassword').required = false;
  document.getElementById('accountPassword').value = '';
  document.getElementById('accountPassword').placeholder = 'Tạo mật khẩu (mặc định: 123456)';
  document.getElementById('accountPasswordGroup').style.display = 'block';
  document.getElementById('accountModalTitle').textContent = 'Thêm nhân viên hỗ trợ';
  document.getElementById('accountRoleGroup').innerHTML = '<label>Vai trò</label><input value="Bộ phận hỗ trợ" readonly>';
  document.getElementById('accountRoleGroup').style.display = 'block';
  document.getElementById('accountIdLabel').textContent = 'Mã nhân viên *';
  document.getElementById('accountViewExtra').style.display = 'none';
  document.getElementById('accountSubmitButton').style.display = 'inline-flex';
  document.getElementById('accountSubmitButton').textContent = 'Lưu người dùng';
  document.getElementById('accountModal').classList.add('show');
}

function closeAccountModal() {
  document.getElementById('accountModal').classList.remove('show');
}

function viewAccount(id) {
  const account = allAccounts.find(x => x.id === id);
  if (!account) return;
  document.getElementById('accountForm').reset();
  document.getElementById('accountEditId').value = id;
  document.getElementById('accountId').value = account.id || '';
  document.getElementById('accountUsername').value = account.username || '';
  document.getElementById('accountName').value = account.name || '';
  document.getElementById('accountEmail').value = account.email || '';
  document.getElementById('accountPhone').value = account.phone || '';
  document.getElementById('accountPassword').value = '';
  document.getElementById('accountPassword').required = false;
  document.getElementById('accountIdLabel').textContent = account.role === 'student' ? 'Mã sinh viên' : 'Mã nhân viên';
  document.getElementById('accountClass').value = account.className || '—';
  document.getElementById('accountMajor').value = account.major || '—';
  document.getElementById('accountRoleGroup').innerHTML = '<label>Vai trò</label><input value="' + roleLabel(account.role) + '" readonly disabled>';
  document.getElementById('accountModalTitle').textContent = 'Thông tin người dùng - ' + account.id;
  setAccountViewMode(true);
  document.getElementById('accountViewExtra').style.display = account.role === 'student' ? 'block' : 'none';
  document.getElementById('accountModal').classList.add('show');
}

document.getElementById('accountForm').addEventListener('submit', async event => {
  event.preventDefault();

  const id = document.getElementById('accountId').value.trim();
  const username = document.getElementById('accountUsername').value.trim();
  const name = document.getElementById('accountName').value.trim();
  const email = document.getElementById('accountEmail').value.trim();
  const phone = document.getElementById('accountPhone').value.trim();
  let password = document.getElementById('accountPassword').value;
  if (!password) password = '123456';

  if (!id) {
    showToast('Vui lòng nhập Mã nhân viên.');
    document.getElementById('accountId').focus();
    return;
  }
  if (!username) {
    showToast('Vui lòng nhập Tên đăng nhập.');
    document.getElementById('accountUsername').focus();
    return;
  }
  if (!name) {
    showToast('Vui lòng nhập Họ và tên nhân viên.');
    document.getElementById('accountName').focus();
    return;
  }
  if (!email) {
    showToast('Vui lòng nhập Địa chỉ email.');
    document.getElementById('accountEmail').focus();
    return;
  }

  // Validate Email
  const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
  if (!emailRegex.test(email)) {
    showToast('Email không đúng định dạng. Vui lòng nhập địa chỉ email hợp lệ (phải có ký tự @ và tên miền).');
    document.getElementById('accountEmail').focus();
    return;
  }

  if (!phone) {
    showToast('Vui lòng nhập Số điện thoại.');
    document.getElementById('accountPhone').focus();
    return;
  }

  // Validate Phone: must be exactly 10 digits
  const phoneRegex = /^[0-9]{10}$/;
  if (!phoneRegex.test(phone)) {
    showToast('Số điện thoại không hợp lệ. Số điện thoại phải gồm đúng 10 chữ số.');
    document.getElementById('accountPhone').focus();
    return;
  }

  if (password.length < 6) {
    showToast('Mật khẩu phải có ít nhất 6 ký tự.');
    document.getElementById('accountPassword').focus();
    return;
  }

  askAccountConfirmation('Bạn có chắc chắn muốn tạo tài khoản nhân viên hỗ trợ mới không?', async () => {
    try {
      const res = await fetch('api/admin/account/save', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          id, username, name, email, phone, password,
          role: 'BoPhanHoTro',
          isEdit: false
        })
      });
      const result = await res.json();
      if (result.success) {
        closeAccountModal();
        await fetchAccounts();
        showToast('Đã tạo tài khoản nhân viên hỗ trợ thành công.');
      } else {
        showToast('Lỗi: ' + (result.message || 'Không thể lưu tài khoản'));
      }
    } catch (err) {
      console.error(err);
      showToast('Lỗi kết nối máy chủ');
    }
  });
});

function toggleAccount(id) {
  const account = allAccounts.find(x => x.id === id);
  if (!account) return;
  if (account.role === 'admin') {
    showToast('Không thể khóa tài khoản Quản trị viên duy nhất của hệ thống!');
    return;
  }

  const action = account.status === 'active' ? 'khóa' : 'mở khóa';
  const newStatus = account.status === 'active' ? 'locked' : 'active';

  askAccountConfirmation('Bạn có chắc chắn muốn ' + action + ' tài khoản ' + account.username + '?', async () => {
    try {
      const res = await fetch('api/admin/account/toggle-status', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ id, status: newStatus })
      });
      const result = await res.json();
      if (result.success) {
        await fetchAccounts();
        showToast('Đã cập nhật trạng thái tài khoản thành công.');
      } else {
        showToast('Lỗi: ' + (result.message || 'Không thể đổi trạng thái'));
      }
    } catch (err) {
      console.error(err);
      showToast('Lỗi kết nối máy chủ');
    }
  });
}

document.addEventListener('DOMContentLoaded', fetchAccounts);
</script>
<%@ include file="/common/layout-bottom.jspf" %>
