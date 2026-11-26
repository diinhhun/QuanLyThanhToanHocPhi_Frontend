<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Hỗ trợ & khiếu nại"); request.setAttribute("pageKey","support-student"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading support-page-heading">
  <div><span class="eyebrow blue">HỖ TRỢ SINH VIÊN</span><h1 class="page-title">Hỗ trợ & khiếu nại</h1><p class="muted">Gửi yêu cầu tra soát giao dịch và theo dõi phản hồi từ bộ phận hỗ trợ.</p></div>
  <button class="btn btn-primary" type="button" onclick="openCreateTicket('')">＋ Gửi yêu cầu hỗ trợ</button>
</div>
<div class="support-tabs" role="tablist" aria-label="Khu vực hỗ trợ">
  <button class="support-tab active" id="supportTransactionsTab" type="button" role="tab" aria-selected="true" aria-controls="supportTransactionsPanel" onclick="switchSupportTab('transactions')">Giao dịch thất bại</button>
  <button class="support-tab" id="supportMyTicketsTab" type="button" role="tab" aria-selected="false" aria-controls="supportMyTicketsPanel" onclick="switchSupportTab('tickets')">Yêu cầu của tôi <span id="myTicketCount" class="support-tab-count">0</span></button>
</div>
<section class="panel support-source-panel support-tab-panel" id="supportTransactionsPanel" role="tabpanel" aria-labelledby="supportTransactionsTab">
  <div class="panel-heading"><div><h3>Giao dịch thất bại</h3><p>Chọn giao dịch chưa có yêu cầu liên quan để gửi yêu cầu hỗ trợ</p></div><span class="count-badge" id="failedTxCount">0 giao dịch thất bại</span></div>
  <div id="failedTxListContainer" class="support-failed-list"></div>
</section>
<section class="panel support-my-panel support-tab-panel" id="supportMyTicketsPanel" role="tabpanel" aria-labelledby="supportMyTicketsTab" hidden>
  <div class="panel-heading"><div><h3>Yêu cầu của tôi</h3><p>Theo dõi trạng thái và xem phản hồi của các yêu cầu đã gửi</p></div><span class="count-badge" id="myTicketCountLabel">0 yêu cầu</span></div>
  <div class="table-wrap"><table class="data-table support-my-table"><thead><tr><th>Mã yêu cầu</th><th>Nội dung</th><th>Thời gian gửi</th><th>Người xử lý</th><th>Trạng thái</th><th></th></tr></thead><tbody id="studentTicketRows"></tbody></table></div>
</section>
<div class="support-modal-backdrop" id="createSupportModal" aria-hidden="true">
 <section class="support-modal" role="dialog" aria-modal="true" aria-labelledby="createSupportTitle">
  <header class="support-modal-head"><div><span class="eyebrow blue">GỬI THÔNG TIN ĐẾN BỘ PHẬN HỖ TRỢ</span><h2 id="createSupportTitle">Gửi yêu cầu hỗ trợ</h2></div><button class="icon-btn" type="button" onclick="closeCreateTicket()" aria-label="Đóng">×</button></header>
  <form id="createSupportForm" class="support-modal-body">
   <label for="supportTxDisplay">Giao dịch liên quan <span class="muted">(không bắt buộc)</span></label>
   <input id="supportTxDisplay" class="support-input" type="text" value="" placeholder="Nhập mã giao dịch hoặc thông tin giao dịch nếu có...">
   <label for="supportSubject">Tiêu đề yêu cầu <b class="required-mark">*</b></label><input id="supportSubject" class="support-input" required maxlength="150" placeholder="Nhập tiêu đề yêu cầu hỗ trợ...">
   <label for="supportMessage">Nội dung <b class="required-mark">*</b></label><textarea id="supportMessage" class="support-textarea" required rows="5" maxlength="3000" placeholder="Mô tả chi tiết vấn đề bạn cần nhà trường hỗ trợ..."></textarea>
   <label for="supportAttachments">Ảnh minh chứng <span class="muted">(không bắt buộc, có thể chọn nhiều ảnh)</span></label>
   <input id="supportAttachments" class="support-file-input" type="file" accept="image/*" multiple>
   <div id="supportAttachmentPreview" class="support-attachment-preview" aria-live="polite"></div>
   <div class="support-modal-actions"><button class="btn btn-outline" type="button" onclick="closeCreateTicket()">Hủy</button><button class="btn btn-primary" type="submit">Gửi yêu cầu</button></div>
  </form>
 </section>
</div>

<div class="support-modal-backdrop" id="studentTicketModal" aria-hidden="true">
 <section class="support-modal support-modal-wide" role="dialog" aria-modal="true" aria-labelledby="studentTicketTitle">
  <header class="support-modal-head"><div><span class="eyebrow blue" id="studentTicketCode">CHI TIẾT YÊU CẦU</span><h2 id="studentTicketTitle">Yêu cầu hỗ trợ</h2></div><button class="icon-btn" type="button" onclick="closeStudentTicket()" aria-label="Đóng">×</button></header>
  <div class="support-modal-body">
   <div class="support-ticket-meta"><span id="studentTicketStatus" class="support-status pending">Chờ tiếp nhận</span><span id="studentTicketCreated"></span></div>
   <div id="studentAssignee" class="support-assignee" hidden>Người xử lý: <b></b></div>
   <section class="support-info-card" id="studentTxCard"><h3>Giao dịch liên quan</h3><dl id="studentTxInfo" class="support-info-grid"></dl></section>
   <section class="support-thread" id="studentMessageThread"></section>
   <form id="studentSupplementForm" class="support-reply-form"><label for="studentSupplement">Bổ sung thông tin</label><textarea id="studentSupplement" class="support-textarea" rows="3" placeholder="Nhập thêm nội dung hoặc thông tin bổ sung..."></textarea><label for="supplementAttachments">Ảnh minh chứng bổ sung <span class="muted">(không bắt buộc)</span></label><input id="supplementAttachments" class="support-file-input" type="file" accept="image/*" multiple><div id="supplementAttachmentPreview" class="support-attachment-preview" aria-live="polite"></div><div class="support-modal-actions"><button class="btn btn-primary" type="submit">Gửi bổ sung</button></div></form>
  </div>
 </section>
</div>
<script src="${pageContext.request.contextPath}/assets/js/support-flow.js?v=2.4" defer></script>
<%@ include file="/common/layout-bottom.jspf" %>
