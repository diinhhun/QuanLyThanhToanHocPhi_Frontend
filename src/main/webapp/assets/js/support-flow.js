(function () {
  'use strict';

  let selectedStudentTicket = null;
  let selectedStaffTicket = null;
  let activeStaffFilter = 'all';

  let cachedStudentData = { failedTransactions: [], tickets: [] };
  let cachedStaffData = { tickets: [], counts: { all: 0, pending: 0, processing: 0, done: 0 } };

  function safe(value) {
    return String(value == null ? '' : value)
      .replace(/[&<>"']/g, c => ({ '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;' }[c]));
  }

  function notify(message) {
    if (typeof showToast === 'function') {
      showToast(message);
    } else {
      alert(message);
    }
  }

  function openModal(id) {
    const el = document.getElementById(id);
    if (el) {
      el.classList.add('show');
      el.setAttribute('aria-hidden', 'false');
    }
  }

  function closeModal(id) {
    const el = document.getElementById(id);
    if (el) {
      el.classList.remove('show');
      el.setAttribute('aria-hidden', 'true');
    }
  }

  function statusLabel(status) {
    if (status === 'done' || status === 'DA_GIAI_QUYET') return 'Đã giải quyết';
    if (status === 'processing' || status === 'DANG_XU_LY') return 'Đang xử lý';
    return 'Chờ tiếp nhận';
  }

  function statusClass(status) {
    if (status === 'done' || status === 'DA_GIAI_QUYET') return 'done';
    if (status === 'processing' || status === 'DANG_XU_LY') return 'processing';
    return 'pending';
  }

  function statusPill(status) {
    return '<span class="support-status ' + statusClass(status) + '">' + statusLabel(status) + '</span>';
  }

  // --- Image Helpers ---
  function fileToDataUrl(file, maxWidth = 1000, maxHeight = 1000, quality = 0.75) {
    return new Promise((resolve) => {
      const reader = new FileReader();
      reader.onload = (e) => {
        const img = new Image();
        img.onload = () => {
          let width = img.width;
          let height = img.height;
          if (width > maxWidth || height > maxHeight) {
            if (width / height > maxWidth / maxHeight) {
              height = Math.round((height * maxWidth) / width);
              width = maxWidth;
            } else {
              width = Math.round((width * maxHeight) / height);
              height = maxHeight;
            }
          }
          const canvas = document.createElement('canvas');
          canvas.width = width;
          canvas.height = height;
          const ctx = canvas.getContext('2d');
          ctx.drawImage(img, 0, 0, width, height);
          resolve(canvas.toDataURL('image/jpeg', quality));
        };
        img.onerror = () => resolve(e.target.result);
        img.src = e.target.result;
      };
      reader.onerror = () => resolve('');
      reader.readAsDataURL(file);
    });
  }

  function normalizeImageUrl(url) {
    if (!url) return '';
    const s = String(url).trim();
    if (!s || s.startsWith('data:') || s.startsWith('http://') || s.startsWith('https://')) return s;
    const ctx = window.CONTEXT_PATH || '';
    if (s.startsWith('/')) {
      return (ctx && !s.startsWith(ctx + '/')) ? (ctx + s) : s;
    }
    return s;
  }

  function parseImages(duongDan) {
    if (!duongDan || !duongDan.trim()) return [];
    const str = duongDan.trim();
    if (str.startsWith('[') && str.endsWith(']')) {
      try {
        const arr = JSON.parse(str);
        if (Array.isArray(arr)) return arr.filter(Boolean).map(normalizeImageUrl);
      } catch (_) {}
    }
    return [normalizeImageUrl(str)];
  }

  function showImageLightbox(src) {
    let lb = document.getElementById('imageLightboxModal');
    if (!lb) {
      lb = document.createElement('div');
      lb.id = 'imageLightboxModal';
      lb.className = 'image-lightbox';
      lb.innerHTML = '<img src="" alt="Ảnh minh chứng phóng to"><span style="position:absolute;top:20px;right:25px;color:#fff;font-size:32px;cursor:pointer;font-weight:700;">&times;</span>';
      lb.onclick = () => lb.classList.remove('active');
      document.body.appendChild(lb);
    }
    lb.querySelector('img').src = src;
    lb.classList.add('active');
  }
  window.showImageLightbox = showImageLightbox;

  let createTicketImages = [];

  function renderCreateAttachmentPreview() {
    const preview = document.getElementById('supportAttachmentPreview');
    if (!preview) return;
    if (createTicketImages.length === 0) {
      preview.innerHTML = '';
      return;
    }
    preview.innerHTML = createTicketImages.map((img, idx) => {
      return '<div class="support-preview-item">' +
        '<img src="' + img.dataUrl + '" alt="' + safe(img.name) + '" onclick="showImageLightbox(\'' + img.dataUrl + '\')" style="cursor:zoom-in;">' +
        '<span>' + safe(img.name) + '</span>' +
        '<button type="button" class="support-preview-remove" onclick="removeCreateImage(' + idx + ')" title="Xóa ảnh">&times;</button>' +
        '</div>';
    }).join('');
  }

  window.removeCreateImage = function (idx) {
    createTicketImages.splice(idx, 1);
    renderCreateAttachmentPreview();
  };

  // --- Student Section ---
  async function loadStudentData() {
    try {
      const res = await fetch('api/support/student');
      const result = await res.json();
      if (result.success && result.data) {
        cachedStudentData = result.data;
        renderStudentPage();
      }
    } catch (err) {
      console.error('Error loading student support data:', err);
    }
  }

  function renderStudentPage() {
    const txBox = document.getElementById('failedTxListContainer');
    if (!txBox) return;

    const failed = cachedStudentData.failedTransactions || [];
    const tickets = cachedStudentData.tickets || [];

    document.getElementById('failedTxCount').textContent = failed.length + ' giao dịch thất bại';
    txBox.innerHTML = failed.length ? failed.map(tx => {
      const ticket = tickets.find(t => t.maGiaoDichLienQuan === tx.maGiaoDich || (t.noiDungYeuCau || '').includes(tx.maGiaoDich));
      const note = ticket ? (ticket.trangThaiYeuCau === 'CHO_TIEP_NHAN' ? 'Đã gửi yêu cầu · Chờ tiếp nhận' : ticket.trangThaiYeuCau === 'DANG_XU_LY' ? 'Đã có phản hồi từ cán bộ · Đang xử lý' : 'Yêu cầu đã giải quyết') : 'Trạng thái: Thất bại';
      const noteClass = ticket ? 'linked' : 'reason';

      return '<button type="button" class="support-failed-item" onclick="handleSupportTransaction(\'' + safe(tx.maGiaoDich) + '\')">' +
        '<span class="support-failed-main">' +
        '<b>' + safe(tx.maGiaoDich) + '</b>' +
        '<small>' + safe(tx.thoiGianGiaoDich) + ' · ' + safe(tx.tenKhoanThu || '') + '</small>' +
        '<em class="' + noteClass + '">' + safe(note) + '</em>' +
        '</span>' +
        '<strong>' + (typeof vnd === 'function' ? vnd(tx.soTien) : tx.soTien + ' ₫') + '</strong>' +
        '<span class="support-arrow">›</span>' +
        '</button>';
    }).join('') : '<div class="empty-cell">Không có giao dịch thất bại nào.</div>';

    const count = document.getElementById('myTicketCount');
    const countLabel = document.getElementById('myTicketCountLabel');
    if (count) count.textContent = tickets.length;
    if (countLabel) countLabel.textContent = tickets.length + ' yêu cầu';

    const tbody = document.getElementById('studentTicketRows');
    if (tbody) {
      tbody.innerHTML = tickets.length ? tickets.map(t => {
        return '<tr>' +
          '<td><code>' + safe(t.maYeuCauHoTro) + '</code></td>' +
          '<td><b>' + safe(t.noiDungYeuCau ? t.noiDungYeuCau.split('\n')[0] : '') + '</b></td>' +
          '<td>' + safe(t.thoiGianGuiYeuCau) + '</td>' +
          '<td>' + (t.phanHoiHoTro ? (safe(t.tenNguoiXuLy) || 'Cán bộ hỗ trợ') : 'Chưa tiếp nhận') + '</td>' +
          '<td>' + statusPill(t.trangThaiYeuCau) + '</td>' +
          '<td><button class="btn btn-small btn-outline" type="button" onclick="openStudentTicket(\'' + safe(t.maYeuCauHoTro) + '\')">Chi tiết</button></td>' +
          '</tr>';
      }).join('') : '<tr><td colspan="6" class="empty-cell">Bạn chưa gửi yêu cầu hỗ trợ nào.</td></tr>';
    }
  }

  window.switchSupportTab = function (tab) {
    const showTickets = tab === 'tickets';
    const txPanel = document.getElementById('supportTransactionsPanel');
    const ticketPanel = document.getElementById('supportMyTicketsPanel');
    const txTab = document.getElementById('supportTransactionsTab');
    const ticketTab = document.getElementById('supportMyTicketsTab');

    if (txPanel) txPanel.hidden = showTickets;
    if (ticketPanel) ticketPanel.hidden = !showTickets;
    if (txTab) {
      txTab.classList.toggle('active', !showTickets);
      txTab.setAttribute('aria-selected', String(!showTickets));
    }
    if (ticketTab) {
      ticketTab.classList.toggle('active', showTickets);
      ticketTab.setAttribute('aria-selected', String(showTickets));
    }
  };

  window.handleSupportTransaction = function (code) {
    const tickets = cachedStudentData.tickets || [];
    const ticket = tickets.find(t => t.maGiaoDichLienQuan === code || (t.noiDungYeuCau || '').includes(code));
    if (ticket) {
      switchSupportTab('tickets');
      notify('Giao dịch này đã có yêu cầu ' + ticket.maYeuCauHoTro + '. Mở mục “Yêu cầu của tôi” để xem chi tiết.');
      return;
    }
    openCreateTicket(code);
  };

  const validImageExts = ['.jpg', '.jpeg', '.png', '.webp', '.gif', '.bmp'];
  function isRealImageFile(file) {
    if (!file) return false;
    const name = (file.name || '').toLowerCase();
    const hasValidExt = validImageExts.some(ext => name.endsWith(ext));
    const hasValidMime = file.type && file.type.startsWith('image/');
    return hasValidExt && hasValidMime;
  }

  let supplementTicketImages = [];

  function renderSupplementAttachmentPreview() {
    const preview = document.getElementById('supplementAttachmentPreview');
    if (!preview) return;
    if (supplementTicketImages.length === 0) {
      preview.innerHTML = '';
      return;
    }
    preview.innerHTML = supplementTicketImages.map((img, idx) => {
      return '<div class="support-preview-item">' +
        '<img src="' + img.dataUrl + '" alt="' + safe(img.name) + '" onclick="showImageLightbox(\'' + img.dataUrl + '\')" style="cursor:zoom-in;">' +
        '<span>' + safe(img.name) + '</span>' +
        '<button type="button" class="support-preview-remove" onclick="removeSupplementImage(' + idx + ')" title="Xóa ảnh">&times;</button>' +
        '</div>';
    }).join('');
  }

  window.removeSupplementImage = function (idx) {
    supplementTicketImages.splice(idx, 1);
    renderSupplementAttachmentPreview();
  };

  async function handleSupplementFileSelect(e) {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;

    for (const f of files) {
      if (!isRealImageFile(f)) {
        notify('Tệp không hợp lệ. Vui lòng chỉ chọn tệp hình ảnh thực sự (JPG, PNG, JPEG, WEBP, GIF...).');
        e.target.value = '';
        return;
      }
    }

    for (const f of files) {
      const dataUrl = await fileToDataUrl(f);
      if (dataUrl) {
        supplementTicketImages.push({ name: f.name, dataUrl });
      }
    }
    renderSupplementAttachmentPreview();
    e.target.value = '';
  }

  window.openCreateTicket = function (txCode) {
    const form = document.getElementById('createSupportForm');
    if (form) form.reset();
    createTicketImages = [];
    renderCreateAttachmentPreview();
    const txDisplay = document.getElementById('supportTxDisplay');
    if (txDisplay) txDisplay.value = txCode || '';
    const preview = document.getElementById('supportAttachmentPreview');
    if (preview) preview.innerHTML = '';
    openModal('createSupportModal');
    setTimeout(() => {
      const sub = document.getElementById('supportSubject');
      if (sub) sub.focus();
    }, 80);
  };

  window.closeCreateTicket = function () {
    closeModal('createSupportModal');
    createTicketImages = [];
    renderCreateAttachmentPreview();
  };

  async function handleCreateFileSelect(e) {
    const files = Array.from(e.target.files || []);
    if (!files.length) return;

    for (const f of files) {
      if (!isRealImageFile(f)) {
        notify('Tệp không hợp lệ. Vui lòng chỉ chọn tệp hình ảnh thực sự (JPG, PNG, JPEG, WEBP, GIF...).');
        e.target.value = '';
        return;
      }
    }

    for (const f of files) {
      const dataUrl = await fileToDataUrl(f);
      if (dataUrl) {
        createTicketImages.push({ name: f.name, dataUrl });
      }
    }
    renderCreateAttachmentPreview();
    e.target.value = '';
  }

  async function submitStudentTicket(event) {
    event.preventDefault();
    const subject = document.getElementById('supportSubject').value.trim();
    const message = document.getElementById('supportMessage').value.trim();
    const txCode = document.getElementById('supportTxDisplay').value.trim();

    if (!subject || !message) {
      notify('Vui lòng nhập đầy đủ tiêu đề và nội dung yêu cầu.');
      return;
    }

    let billUrl = null;
    if (createTicketImages.length === 1) {
      billUrl = createTicketImages[0].dataUrl;
    } else if (createTicketImages.length > 1) {
      billUrl = JSON.stringify(createTicketImages.map(x => x.dataUrl));
    }

    const submitBtn = event.submitter || document.querySelector('#createSupportForm button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
      const payload = { subject, message, txCode };
      if (billUrl) {
        payload.billUrl = billUrl;
      }

      const res = await fetch('api/support/create', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      const result = await res.json();
      if (result.success) {
        closeModal('createSupportModal');
        createTicketImages = [];
        renderCreateAttachmentPreview();
        document.getElementById('createSupportForm').reset();
        await loadStudentData();
        switchSupportTab('tickets');
        notify('Đã gửi yêu cầu hỗ trợ thành công. Yêu cầu đang ở trạng thái Chờ tiếp nhận.');
      } else {
        notify('Lỗi: ' + (result.message || 'Không thể gửi yêu cầu'));
      }
    } catch (err) {
      console.error(err);
      notify('Lỗi kết nối máy chủ');
    } finally {
      if (submitBtn) submitBtn.disabled = false;
    }
  }

  function renderStudentTicketDetail() {
    const tickets = cachedStudentData.tickets || [];
    const t = tickets.find(x => x.maYeuCauHoTro === selectedStudentTicket);
    if (!t) return;

    document.getElementById('studentTicketCode').textContent = t.maYeuCauHoTro;
    document.getElementById('studentTicketTitle').textContent = t.noiDungYeuCau ? t.noiDungYeuCau.split('\n')[0] : 'Yêu cầu hỗ trợ';
    document.getElementById('studentTicketStatus').className = 'support-status ' + statusClass(t.trangThaiYeuCau);
    document.getElementById('studentTicketStatus').textContent = statusLabel(t.trangThaiYeuCau);
    document.getElementById('studentTicketCreated').textContent = 'Ngày gửi: ' + t.thoiGianGuiYeuCau;

    const assignee = document.getElementById('studentAssignee');
    if (assignee) {
      assignee.hidden = !t.phanHoiHoTro && !t.tenNguoiXuLy;
      const b = assignee.querySelector('b');
      if (b) b.textContent = t.tenNguoiXuLy ? t.tenNguoiXuLy : (t.phanHoiHoTro ? 'Cán bộ hỗ trợ' : 'Chưa tiếp nhận');
    }

    const txCard = document.getElementById('studentTxCard');
    const txInfo = document.getElementById('studentTxInfo');
    if (txCard && txInfo) {
      if (t.maGiaoDichLienQuan) {
        const linkedTx = (cachedStudentData.failedTransactions || []).find(tx => tx.maGiaoDich === t.maGiaoDichLienQuan);
        txCard.hidden = false;
        txInfo.innerHTML = '<dt>Mã giao dịch</dt><dd><code>' + safe(t.maGiaoDichLienQuan) + '</code></dd>' +
          (linkedTx ? '<dt>Khoản thu</dt><dd>' + safe(linkedTx.tenKhoanThu || '—') + '</dd>' +
            '<dt>Số tiền</dt><dd>' + (typeof vnd === 'function' ? vnd(linkedTx.soTien) : linkedTx.soTien + ' ₫') + '</dd>' +
            '<dt>Thời gian giao dịch</dt><dd>' + safe(linkedTx.thoiGianGiaoDich || '—') + '</dd>' : '');
      } else {
        txCard.hidden = true;
        txInfo.innerHTML = '';
      }
    }

    const messages = [];
    const studentImages = parseImages(t.duongDanAnhBill);
    messages.push({
      from: 'student',
      name: t.hoTenSinhVien || 'Sinh viên',
      role: 'Sinh viên',
      time: t.thoiGianGuiYeuCau,
      text: t.noiDungYeuCau || '',
      images: studentImages
    });

    if (t.phanHoiHoTro) {
      messages.push({
        from: 'staff',
        name: t.tenNguoiXuLy || 'Cán bộ hỗ trợ',
        role: 'Bộ phận hỗ trợ',
        time: t.thoiGianPhanHoi || '',
        text: t.phanHoiHoTro
      });
    }

    const thread = document.getElementById('studentMessageThread');
    if (thread) {
      thread.innerHTML = messages.map(m => {
        let attachHtml = '';
        if (m.images && m.images.length > 0) {
          attachHtml = '<div class="support-message-attachments">' +
            m.images.map((src, i) => {
              return '<a href="javascript:void(0)" class="support-attachment-card" onclick="showImageLightbox(\'' + safe(src) + '\')">' +
                '<img src="' + safe(src) + '" alt="Ảnh minh chứng ' + (i + 1) + '">' +
                '<span>Xem ảnh ' + (i + 1) + ' ↗</span>' +
                '</a>';
            }).join('') +
            '</div>';
        }
        return '<article class="support-message ' + (m.from === 'staff' ? 'staff' : 'student') + '">' +
          '<header><b>' + safe(m.name) + '</b><span>' + safe(m.role) + '</span><time>' + safe(m.time) + '</time></header>' +
          '<p>' + safe(m.text).replace(/\n/g, '<br>') + '</p>' +
          attachHtml +
          '</article>';
      }).join('');
    }

    const form = document.getElementById('studentSupplementForm');
    if (form) {
      form.hidden = (t.trangThaiYeuCau === 'DA_GIAI_QUYET');
      supplementTicketImages = [];
      renderSupplementAttachmentPreview();
    }
  }

  window.openStudentTicket = function (id) {
    selectedStudentTicket = id;
    renderStudentTicketDetail();
    openModal('studentTicketModal');
  };

  window.closeStudentTicket = function () {
    closeModal('studentTicketModal');
    selectedStudentTicket = null;
    supplementTicketImages = [];
    renderSupplementAttachmentPreview();
  };

  async function submitStudentSupplement(event) {
    event.preventDefault();
    const text = document.getElementById('studentSupplement').value.trim();
    if (!text) {
      notify('Vui lòng nhập nội dung cần bổ sung.');
      document.getElementById('studentSupplement').focus();
      return;
    }

    let extraImages = null;
    if (supplementTicketImages.length === 1) {
      extraImages = supplementTicketImages[0].dataUrl;
    } else if (supplementTicketImages.length > 1) {
      extraImages = JSON.stringify(supplementTicketImages.map(x => x.dataUrl));
    }

    const submitBtn = event.submitter || document.querySelector('#studentSupplementForm button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
      const payload = {
        ticketId: selectedStudentTicket,
        text: text
      };
      if (extraImages) {
        payload.extraImages = extraImages;
      }

      const res = await fetch('api/support/supplement', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify(payload)
      });
      const result = await res.json();
      if (result.success) {
        document.getElementById('studentSupplement').value = '';
        supplementTicketImages = [];
        renderSupplementAttachmentPreview();
        await loadStudentData();
        renderStudentTicketDetail();
        notify('Đã gửi thông tin bổ sung thành công.');
      } else {
        notify('Lỗi: ' + (result.message || 'Không thể gửi bổ sung'));
      }
    } catch (err) {
      console.error(err);
      notify('Lỗi kết nối máy chủ');
    } finally {
      if (submitBtn) submitBtn.disabled = false;
    }
  }

  // --- Staff Section ---
  async function loadStaffData() {
    try {
      const res = await fetch('api/support/staff?filter=' + encodeURIComponent(activeStaffFilter));
      const result = await res.json();
      if (result.success && result.data) {
        cachedStaffData = result.data;
        renderStaffPage();
      }
    } catch (err) {
      console.error('Error loading staff support data:', err);
    }
  }

  function renderStaffPage() {
    const root = document.getElementById('staffTicketList');
    if (!root) return;

    const counts = cachedStaffData.counts || {};
    document.getElementById('supportAllCount').textContent = counts.all || 0;
    document.getElementById('supportPendingCount').textContent = counts.pending || 0;
    document.getElementById('supportProcessingCount').textContent = counts.processing || 0;
    document.getElementById('supportDoneCount').textContent = counts.done || 0;

    const list = cachedStaffData.tickets || [];
    root.innerHTML = list.length ? list.map(t => {
      return '<button type="button" class="support-staff-ticket ' + (selectedStaffTicket === t.maYeuCauHoTro ? 'selected' : '') + '" onclick="selectStaffTicket(\'' + safe(t.maYeuCauHoTro) + '\')">' +
        '<span class="support-staff-ticket-top"><code>' + safe(t.maYeuCauHoTro) + '</code>' + statusPill(t.trangThaiYeuCau) + '</span>' +
        '<b>' + safe(t.noiDungYeuCau ? t.noiDungYeuCau.split('\n')[0] : '') + '</b>' +
        '<small>' + safe(t.hoTenSinhVien) + ' · ' + safe(t.maNguoiDung) + '</small>' +
        '<small>' + safe(t.thoiGianGuiYeuCau) + '</small>' +
        '</button>';
    }).join('') : '<div class="empty-cell support-empty">Không có yêu cầu trong trạng thái này.</div>';

    if (selectedStaffTicket && list.some(t => t.maYeuCauHoTro === selectedStaffTicket)) {
      renderStaffDetail();
    } else if (!selectedStaffTicket) {
      document.getElementById('staffTicketDetail').innerHTML = '<div class="empty-state"><div>☏</div><h3>Chưa chọn yêu cầu</h3><p>Chọn một yêu cầu ở danh sách bên trái để xem nội dung sinh viên gửi.</p></div>';
    }
  }

  window.setSupportFilter = function (filter) {
    activeStaffFilter = filter;
    selectedStaffTicket = null;
    document.querySelectorAll('.support-stats .ticket-stat').forEach(b => {
      b.classList.toggle('active', b.dataset.filter === filter);
    });
    loadStaffData();
  };

  window.selectStaffTicket = function (id) {
    selectedStaffTicket = id;
    renderStaffPage();
  };

  async function refreshSelectedStaffDetail() {
    if (!selectedStaffTicket) return;
    const list = cachedStaffData.tickets || [];
    const found = list.find(x => x.maYeuCauHoTro === selectedStaffTicket);
    if (found) {
      renderStaffDetail(found);
      return;
    }
    try {
      const res = await fetch('api/support/detail?id=' + encodeURIComponent(selectedStaffTicket));
      const result = await res.json();
      if (result.success && result.data) {
        renderStaffDetail(result.data);
      }
    } catch (err) {
      console.error('Error fetching ticket detail:', err);
    }
  }

  function renderStaffDetail(explicitTicket) {
    const list = cachedStaffData.tickets || [];
    const t = explicitTicket || list.find(x => x.maYeuCauHoTro === selectedStaffTicket);
    if (!t) return;

    const curStaff = cachedStaffData.currentStaff || {};
    const curStaffId = curStaff.id;

    const locked = (t.trangThaiYeuCau === 'DA_GIAI_QUYET');
    const isPending = (t.trangThaiYeuCau === 'CHO_TIEP_NHAN');
    const isOwner = !t.maNguoiXuLy || (curStaffId && t.maNguoiXuLy === curStaffId);

    let accept = '';
    let action = '';

    if (isPending) {
      accept = '<div class="support-accept-box"><p>Yêu cầu này đang chờ cán bộ tiếp nhận.</p><button class="btn btn-primary" type="button" onclick="acceptSupportTicket()">Tiếp nhận yêu cầu</button></div>';
    } else if (!isOwner) {
      const staffName = t.tenNguoiXuLy || t.maNguoiXuLy || 'cán bộ khác';
      action = '<div class="support-readonly-note" style="background:#fffbe6;border:1px solid #ffe58f;padding:14px 18px;border-radius:10px;margin-top:16px;color:#ad6800;font-size:12px;line-height:1.6;">' +
        '<b>ℹ Chế độ chỉ xem:</b> Yêu cầu này đang được phân công và xử lý bởi cán bộ <b>' + safe(staffName) + '</b>. Bạn có thể theo dõi nội dung nhưng không thể thay đổi trạng thái hoặc phản hồi thay.' +
        '</div>';
    } else if (!locked) {
      action = '<form id="staffReplyForm" class="support-staff-reply">' +
        '<label for="staffReplyText">Phản hồi cho sinh viên</label>' +
        '<textarea id="staffReplyText" class="support-textarea" rows="4" required placeholder="Nhập nội dung phản hồi cho sinh viên..."></textarea>' +
        '<div class="support-staff-reply-bottom">' +
        '<label>Sau khi gửi' +
        '<select id="staffNextStatus" class="support-input">' +
        '<option value="processing">Tiếp tục xử lý</option>' +
        '<option value="done">Đã giải quyết</option>' +
        '</select>' +
        '</label>' +
        '<button class="btn btn-primary" type="submit">Gửi phản hồi</button>' +
        '</div>' +
        '</form>';
    } else {
      action = '<div class="support-complete-note">Yêu cầu đã được giải quyết</div>';
    }

    const messages = [];
    const studentImages = parseImages(t.duongDanAnhBill);
    messages.push({
      from: 'student',
      name: t.hoTenSinhVien || 'Sinh viên',
      role: 'Sinh viên',
      time: t.thoiGianGuiYeuCau,
      text: t.noiDungYeuCau || '',
      images: studentImages
    });

    if (t.phanHoiHoTro) {
      messages.push({
        from: 'staff',
        name: t.tenNguoiXuLy || 'Bộ phận hỗ trợ',
        role: 'Bộ phận hỗ trợ',
        time: t.thoiGianPhanHoi || '',
        text: t.phanHoiHoTro
      });
    }

    const messagesHtml = messages.map(m => {
      let attachHtml = '';
      if (m.images && m.images.length > 0) {
        attachHtml = '<div class="support-message-attachments">' +
          m.images.map((src, i) => {
            return '<a href="javascript:void(0)" class="support-attachment-card" onclick="showImageLightbox(\'' + safe(src) + '\')">' +
              '<img src="' + safe(src) + '" alt="Ảnh minh chứng ' + (i + 1) + '">' +
              '<span>Xem ảnh ' + (i + 1) + ' ↗</span>' +
              '</a>';
          }).join('') +
          '</div>';
      }
      return '<article class="support-message ' + (m.from === 'staff' ? 'staff' : 'student') + '">' +
        '<header><b>' + safe(m.name) + '</b><span>' + safe(m.role) + '</span><time>' + safe(m.time) + '</time></header>' +
        '<p>' + safe(m.text).replace(/\n/g, '<br>') + '</p>' +
        attachHtml +
        '</article>';
    }).join('');

    document.getElementById('staffTicketDetail').innerHTML =
      '<div class="support-detail-heading">' +
      '<div>' +
      '<span class="eyebrow blue">MÃ YÊU CẦU: ' + safe(t.maYeuCauHoTro) + '</span>' +
      '<h2>' + safe(t.noiDungYeuCau ? t.noiDungYeuCau.split('\n')[0] : 'Yêu cầu hỗ trợ') + '</h2>' +
      '<p>Ngày gửi: ' + safe(t.thoiGianGuiYeuCau) + '</p>' +
      '</div>' +
      statusPill(t.trangThaiYeuCau) +
      '</div>' +
      '<section class="support-info-card">' +
      '<h3>Thông tin sinh viên gửi yêu cầu</h3>' +
      '<dl class="support-info-grid">' +
      '<dt>Họ và tên</dt><dd>' + safe(t.hoTenSinhVien) + '</dd>' +
      '<dt>Mã sinh viên</dt><dd>' + safe(t.maNguoiDung) + '</dd>' +
      '<dt>Lớp sinh hoạt</dt><dd>' + safe(t.maLop || '—') + '</dd>' +
      '<dt>Email liên hệ</dt><dd>' + safe(t.email || '—') + '</dd>' +
      '<dt>Số điện thoại</dt><dd>' + safe(t.soDienThoai || '—') + '</dd>' +
      '</dl>' +
      '</section>' +
      '<section class="support-thread-section">' +
      '<h3>Nội dung và lịch sử trao đổi</h3>' +
      '<div class="support-thread">' + messagesHtml + '</div>' +
      '</section>' +
      accept + action;

    const replyForm = document.getElementById('staffReplyForm');
    if (replyForm) replyForm.addEventListener('submit', submitStaffReply);
  }

  window.acceptSupportTicket = async function () {
    if (!selectedStaffTicket) return;
    const btn = document.querySelector('.support-accept-box button');
    if (btn) btn.disabled = true;
    try {
      const res = await fetch('api/support/reply', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ticketId: selectedStaffTicket,
          status: 'processing',
          reply: 'Bộ phận hỗ trợ đã tiếp nhận yêu cầu và đang tiến hành xử lý.'
        })
      });
      const result = await res.json();
      if (result.success) {
        await loadStaffData();
        await refreshSelectedStaffDetail();
        notify('Đã tiếp nhận yêu cầu ' + selectedStaffTicket + '. Trạng thái chuyển sang Đang xử lý.');
      } else {
        notify('Lỗi: ' + (result.message || 'Không thể tiếp nhận yêu cầu'));
      }
    } catch (err) {
      console.error(err);
      notify('Lỗi tiếp nhận yêu cầu');
    } finally {
      if (btn) btn.disabled = false;
    }
  };

  async function submitStaffReply(event) {
    event.preventDefault();
    const replyInput = document.getElementById('staffReplyText');
    const text = replyInput ? replyInput.value.trim() : '';
    const nextStatus = document.getElementById('staffNextStatus').value;
    if (!text) {
      notify('Vui lòng nhập nội dung phản hồi.');
      if (replyInput) replyInput.focus();
      return;
    }

    const submitBtn = event.submitter || document.querySelector('#staffReplyForm button[type="submit"]');
    if (submitBtn) submitBtn.disabled = true;

    try {
      const res = await fetch('api/support/reply', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
          ticketId: selectedStaffTicket,
          status: nextStatus,
          reply: text
        })
      });
      const result = await res.json();
      if (result.success) {
        await loadStaffData();
        await refreshSelectedStaffDetail();
        notify(nextStatus === 'done' ? 'Đã phản hồi và giải quyết yêu cầu.' : 'Đã gửi phản hồi hỗ trợ.');
      } else {
        notify('Lỗi: ' + (result.message || 'Không thể gửi phản hồi'));
      }
    } catch (err) {
      console.error(err);
      notify('Lỗi gửi phản hồi');
    } finally {
      if (submitBtn) submitBtn.disabled = false;
    }
  }

  document.addEventListener('DOMContentLoaded', function () {
    if (document.getElementById('failedTxListContainer')) {
      loadStudentData();
      const createForm = document.getElementById('createSupportForm');
      if (createForm) createForm.addEventListener('submit', submitStudentTicket);
      const fileInput = document.getElementById('supportAttachments');
      if (fileInput) fileInput.addEventListener('change', handleCreateFileSelect);
      const supplementForm = document.getElementById('studentSupplementForm');
      if (supplementForm) supplementForm.addEventListener('submit', submitStudentSupplement);
      const supplementFileInput = document.getElementById('supplementAttachments');
      if (supplementFileInput) supplementFileInput.addEventListener('change', handleSupplementFileSelect);

      const urlTx = new URLSearchParams(location.search).get('txCode');
      if (urlTx) {
        setTimeout(() => openCreateTicket(urlTx), 200);
      }
    }

    if (document.getElementById('staffTicketList')) {
      loadStaffData();
    }

    document.querySelectorAll('.support-modal-backdrop').forEach(backdrop => {
      backdrop.addEventListener('click', e => {
        if (e.target === backdrop) closeModal(backdrop.id);
      });
    });

    document.addEventListener('keydown', e => {
      if (e.key === 'Escape') {
        closeModal('createSupportModal');
        closeModal('studentTicketModal');
      }
    });
  });
})();
