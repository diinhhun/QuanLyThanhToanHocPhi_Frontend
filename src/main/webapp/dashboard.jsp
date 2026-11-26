<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<% request.setAttribute("pageTitle","Tổng quan"); request.setAttribute("pageKey","dashboard"); request.setAttribute("requiredRole","student"); %>
<%@ include file="/common/layout-top.jspf" %>
<section class="welcome-row">
    <div><span class="eyebrow blue">STUDENT FINANCE PORTAL</span><h1 class="page-title">Xin chào, <span id="welcomeName"></span> 👋</h1><p class="muted">Theo dõi tình hình học phí và các khoản phí dịch vụ của bạn.</p></div>
    <a class="btn btn-primary" href="fees.jsp">Tra cứu công nợ <span>→</span></a>
</section>
<div class="stats-grid">
    <article class="stat-card"><div class="stat-icon blue-bg">₫</div><div><small>Tổng nợ cần thanh toán</small><strong id="dashDue">—</strong><span class="stat-foot">Các khoản chưa hoàn tất</span></div></article>
    <article class="stat-card"><div class="stat-icon orange-bg">◷</div><div><small>Khoản chưa thanh toán</small><strong id="dashUnpaid">—</strong><span class="stat-foot">Cần hoàn thành đúng hạn</span></div></article>
    <article class="stat-card"><div class="stat-icon green-bg">✓</div><div><small>Giao dịch thành công</small><strong id="dashPaid">—</strong><span class="stat-foot">Đã ghi nhận trên hệ thống</span></div></article>
</div>
<div class="dashboard-grid">
    <section class="panel">
        <div class="panel-heading"><div><h3>Truy cập nhanh</h3><p>Các chức năng thường dùng</p></div></div>
        <div class="quick-grid">
            <a href="fees.jsp" class="quick-card"><span class="quick-icon">▤</span><b>Tra cứu học phí</b><small>Xem khoản thu và công nợ</small></a>
            <a href="history.jsp" class="quick-card"><span class="quick-icon">◷</span><b>Lịch sử &amp; Biên lai</b><small>Tra cứu giao dịch</small></a>
            <a href="support-student.jsp" class="quick-card"><span class="quick-icon">☏</span><b>Yêu cầu hỗ trợ</b><small>Gửi thắc mắc, khiếu nại</small></a>
        </div>
    </section>
    <section class="panel profile-panel">
        <div class="panel-heading"><div><h3>Thông tin sinh viên</h3><p>Thông tin tài khoản đang đăng nhập</p></div><span class="status status-success">Đang hoạt động</span></div>
        <div class="profile-avatar">NA</div><h3 class="profile-name" id="profileName"></h3><p class="muted center" id="profileRole">Sinh viên</p>
        <div class="profile-details"><div><small>Mã sinh viên</small><b id="profileCode"></b></div><div><small>Lớp sinh hoạt</small><b id="profileClass"></b></div><div><small>Khoa / Ngành</small><b id="profileMajor"></b></div></div>
    </section>
</div>
<section class="panel notice-panel"><span class="notice-icon">i</span><div><b>Lưu ý về thanh toán</b><p>Chỉ thực hiện thanh toán qua kênh được nhà trường công bố. Sau khi giao dịch thành công, sinh viên có thể tra cứu và in biên lai điện tử tại mục Lịch sử &amp; Biên lai.</p></div></section>
<script>
document.addEventListener('DOMContentLoaded',()=>{
 const u=demoUser(),tx=readUserData('transactions',[]),paid=readUserData('paidFees',[]);
 ['welcomeName','profileName'].forEach(id=>document.getElementById(id).textContent=u.name);
 document.getElementById('profileCode').textContent=u.code;document.getElementById('profileClass').textContent=u.className||'—';
 document.getElementById('profileMajor').textContent=u.major||'—';
 document.getElementById('dashPaid').textContent=tx.filter(t=>t.status==='Thành công').length+' giao dịch';
 document.getElementById('dashDue').textContent=paid.includes('KP05')?'0 ₫':'200.000 ₫';
 document.getElementById('dashUnpaid').textContent=paid.includes('KP05')?'0 khoản':'1 khoản';
});
</script>
<%@ include file="/common/layout-bottom.jspf" %>
