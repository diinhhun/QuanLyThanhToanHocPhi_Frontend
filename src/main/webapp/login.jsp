<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <title>Đăng nhập | Hệ thống quản lý học phí</title>
    <%@ include file="/common/head.jspf" %>
</head>
<body class="login-page">
<div class="login-layout">
    <section class="login-intro">
        <div class="login-brand"><span class="brand-mark">PTIT</span><span><b>STUDENT FINANCE PORTAL</b><small>HỆ THỐNG QUẢN LÝ THANH TOÁN</small></span></div>
        <div class="intro-copy">
            <span class="eyebrow">CỔNG THANH TOÁN TRỰC TUYẾN</span>
            <h1>Quản lý học phí<br>và phí dịch vụ<br><em>thật đơn giản.</em></h1>
            <p>Tra cứu công nợ, thanh toán trực tuyến, theo dõi giao dịch và quản lý biên lai trên cùng một hệ thống.</p>
            <div class="intro-points"><span>✓ Tra cứu khoản thu</span><span>✓ Thanh toán VietQR</span><span>✓ Hỗ trợ trực tuyến</span></div>
        </div>
        <div class="intro-foot">Giao diện minh họa nghiệp vụ dành cho môi trường đại học</div>
    </section>
    <section class="login-side">
        <div class="login-card">
            <div class="login-icon">PTIT</div>
            <span class="eyebrow blue">CHÀO MỪNG BẠN</span>
            <h2>Đăng nhập hệ thống</h2>
            <p class="muted">Sử dụng tài khoản được cấp để truy cập.</p>
            <form id="loginForm" method="POST" action="javascript:void(0);">
                <label for="loginUser">Tên đăng nhập</label>
                <input id="loginUser" name="username" autocomplete="username" placeholder="Nhập tên đăng nhập" required>
                <label for="loginPassword">Mật khẩu</label>
                <input id="loginPassword" name="password" type="password" autocomplete="current-password" placeholder="Nhập mật khẩu" required>
                <div style="display:flex;justify-content:flex-end;margin:2px 0 6px;font-size:10px;">
                    <a href="#" id="forgotPasswordLink" style="color:var(--blue);font-weight:700;">Quên mật khẩu?</a>
                </div>
                <div id="forgotPasswordPanel" hidden style="margin:8px 0 12px;padding:12px;border:1px solid var(--border);border-radius:10px;background:#f7f9ff;font-size:12px;">
                    <p style="margin:0 0 8px;color:var(--text);">Đơn xin cấp lại mật khẩu được thực hiện qua biểu mẫu bên ngoài hệ thống:</p>
                    <a href="https://docs.google.com/forms/u/0/" target="_blank" rel="noopener noreferrer" style="color:var(--blue);font-weight:700;text-decoration:underline;">Đơn xin cấp lại mật khẩu</a>
                </div>
                <p class="form-error" id="loginError" role="alert" style="display:none; color:#b91c1c; background:#fee2e2; border:1px solid #fecaca; padding:9px 12px; border-radius:8px; font-size:13px; margin:8px 0 12px; font-weight:500; text-align:center;"></p>
                <button class="btn btn-primary btn-full" id="btnLoginSubmit" type="submit">ĐĂNG NHẬP HỆ THỐNG</button>
            </form>
<p class="login-legal">Vui lòng sử dụng tài khoản do nhà trường cấp để đăng nhập vào hệ thống.</p>
        </div>
    </section>
</div>
<script>
    const forgotPasswordLink = document.getElementById('forgotPasswordLink');
    const forgotPasswordPanel = document.getElementById('forgotPasswordPanel');
    const loginForm = document.getElementById('loginForm');
    forgotPasswordLink.addEventListener('click', function (event) {
        event.preventDefault();
        forgotPasswordPanel.hidden = false;
    });
</script>
</body>
</html>
