<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Tiếp nhận yêu cầu hỗ trợ"); request.setAttribute("pageKey","support-staff"); request.setAttribute("requiredRole","staff"); %>
<%@ include file="/common/layout-top.jspf" %>
<div class="page-heading support-page-heading"><div><span class="eyebrow blue">BỘ PHẬN HỖ TRỢ</span><h1 class="page-title">Tiếp nhận & xử lý yêu cầu</h1><p class="muted">Tiếp nhận yêu cầu do sinh viên gửi, trao đổi và cập nhật kết quả xử lý.</p></div></div>
<div class="ticket-stats support-stats">
 <button class="ticket-stat active" data-filter="all" onclick="setSupportFilter('all')"><small>Tất cả</small><b id="supportAllCount">0</b></button>
 <button class="ticket-stat" data-filter="pending" onclick="setSupportFilter('pending')"><small>Chờ tiếp nhận</small><b id="supportPendingCount">0</b></button>
 <button class="ticket-stat" data-filter="processing" onclick="setSupportFilter('processing')"><small>Đang xử lý</small><b id="supportProcessingCount">0</b></button>
 <button class="ticket-stat" data-filter="done" onclick="setSupportFilter('done')"><small>Đã giải quyết</small><b id="supportDoneCount">0</b></button>
</div>
<div class="support-staff-layout">
 <section class="panel support-staff-list-panel"><div class="panel-heading"><div><h3>Danh sách yêu cầu</h3><p>Chọn một yêu cầu để xem thông tin và xử lý</p></div></div><div id="staffTicketList" class="support-staff-list"></div></section>
 <section class="panel support-staff-detail-panel"><div id="staffTicketDetail" class="empty-state"><div>☏</div><h3>Chưa chọn yêu cầu</h3><p>Chọn một yêu cầu ở danh sách bên trái để xem nội dung sinh viên gửi.</p></div></section>
</div>
<script src="${pageContext.request.contextPath}/assets/js/support-flow.js?v=2.4" defer></script>
<%@ include file="/common/layout-bottom.jspf" %>
