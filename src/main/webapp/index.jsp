<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<!DOCTYPE html>
<html lang="vi">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Cổng thông tin thanh toán học phí | PTIT</title>
    <link rel="stylesheet" href="${pageContext.request.contextPath}/assets/css/portal-home.css">
</head>
<body>
<header class="site-header">
    <div class="header-inner">
        <a class="site-brand" href="#" aria-disabled="true" tabindex="-1">
            <span class="brand-emblem">PTIT</span>
            <span class="brand-copy"><strong>PTIT</strong><small>CỔNG THANH TOÁN SINH VIÊN</small></span>
        </a>
        <nav class="main-nav" id="mainNav" aria-hidden="true"></nav>
        <div class="header-actions">
            <a class="header-cta" href="${pageContext.request.contextPath}/login.jsp">Đăng nhập</a>
        </div>
    </div>
</header>

<main>
    <section class="hero-section">
        <div class="hero-inner">
            <div class="hero-content">
                <span class="hero-kicker"><span class="kicker-dot"></span> CỔNG THÔNG TIN SINH VIÊN PTIT</span>
                <h1>Thanh toán học phí<br><em>nhanh chóng, an toàn</em></h1>
                <p>Chủ động tra cứu các khoản thu, thực hiện thanh toán trực tuyến và quản lý biên lai của bạn trên cùng một hệ thống.</p>
                <div class="hero-actions">
                    <a class="primary-button" href="${pageContext.request.contextPath}/login.jsp">Bắt đầu ngay</a>
                    <a class="text-button" href="${pageContext.request.contextPath}/login.jsp">Đăng nhập để tra cứu</a>
                </div>
                <div class="hero-assurance">
                    <span><b>✓</b> Tra cứu minh bạch</span>
                    <span><b>✓</b> Thanh toán tiện lợi</span>
                    <span><b>✓</b> Biên lai điện tử</span>
                </div>
            </div>
            <div class="hero-visual" aria-label="Minh họa thanh toán học phí">
                <div class="visual-orbit orbit-one"></div><div class="visual-orbit orbit-two"></div>
                <div class="visual-card main-visual-card">
                    <div class="visual-card-top"><span class="mini-logo">PTIT</span><span class="secure-pill">● BẢO MẬT</span></div>
                    <div class="visual-label">TỔNG QUAN THANH TOÁN</div>
                    <div class="visual-amount">Học phí &amp; dịch vụ</div>
                    <div class="visual-divider"></div>
                    <div class="visual-row"><span>Trạng thái tài khoản</span><b class="paid-state">Sẵn sàng</b></div>
                    <div class="visual-row"><span>Phương thức</span><b>Chuyển khoản / QR</b></div>
                    <div class="visual-bottom"><span class="visual-check">✓</span><span><b>Thanh toán trực tuyến</b><small>Thao tác thuận tiện mọi lúc</small></span></div>
                </div>
                <div class="floating-chip chip-top"> Theo dõi công nợ</div>
                <div class="floating-chip chip-bottom"><span>▣</span> Biên lai điện tử</div>
                <div class="hero-decoration decor-a"></div><div class="hero-decoration decor-b"></div>
            </div>
        </div>
    </section>

    <section class="service-section section-wrap">
        <div class="section-heading">
            <div><span class="section-kicker">DỊCH VỤ TRỰC TUYẾN</span><h2>Mọi thao tác trong <em>một nơi</em></h2>
            <p>Chọn chức năng bạn cần để bắt đầu sử dụng hệ thống.</p></div>
            <a class="all-services" href="${pageContext.request.contextPath}/login.jsp">Đăng nhập để sử dụng</a>
        </div>
        <div class="service-grid">
            <a class="service-card" href="${pageContext.request.contextPath}/fees.jsp"><span class="service-icon icon-blue">⌕</span><span class="service-title">Tra cứu học phí</span><span class="service-desc">Xem các khoản học phí, phí dịch vụ và tình trạng công nợ.</span><span class="service-arrow">Tìm hiểu</span></a>
            <a class="service-card" href="${pageContext.request.contextPath}/history.jsp"><span class="service-icon icon-violet">◷</span><span class="service-title">Lịch sử giao dịch</span><span class="service-desc">Theo dõi các giao dịch đã thực hiện và trạng thái thanh toán.</span><span class="service-arrow">Xem lịch sử</span></a>
            <a class="service-card" href="${pageContext.request.contextPath}/history.jsp"><span class="service-icon icon-orange">▤</span><span class="service-title">Biên lai điện tử</span><span class="service-desc">Tra cứu và in biên lai từ các giao dịch đã thanh toán thành công.</span><span class="service-arrow">Đăng nhập để xem</span></a>
        </div>
    </section>

    <section class="how-section">
        <div class="section-wrap how-inner">
            <div class="how-copy"><span class="section-kicker">ĐƠN GIẢN &amp; THUẬN TIỆN</span><h2>Hoàn tất thanh toán<br><em>chỉ với vài bước</em></h2><p>Quy trình rõ ràng giúp sinh viên dễ dàng theo dõi và chủ động hoàn thành nghĩa vụ tài chính.</p>
                <a class="primary-button" href="${pageContext.request.contextPath}/login.jsp">Đăng nhập sử dụng</a>
            </div>
            <div class="steps-list">
                <div class="step-item"><span class="step-number">01</span><div><b>Đăng nhập hệ thống</b><p>Sử dụng tài khoản sinh viên được cấp.</p></div></div>
                <div class="step-item"><span class="step-number">02</span><div><b>Tra cứu khoản phải nộp</b><p>Kiểm tra học phí và các khoản phí dịch vụ.</p></div></div>
                <div class="step-item"><span class="step-number">03</span><div><b>Thực hiện thanh toán</b><p>Chọn khoản phí và làm theo hướng dẫn thanh toán.</p></div></div>
                <div class="step-item"><span class="step-number">04</span><div><b>Kiểm tra biên lai</b><p>Theo dõi trạng thái và xem lại chứng từ giao dịch.</p></div></div>
            </div>
        </div>
    </section>

    <section class="support-strip section-wrap">
        <div class="support-icon">?</div><div><b>Cần hỗ trợ về học phí hoặc giao dịch?</b><p>Gửi yêu cầu để bộ phận phụ trách tiếp nhận và phản hồi.</p></div>
        <a href="${pageContext.request.contextPath}/support-student.jsp">Gửi yêu cầu hỗ trợ</a>
    </section>
</main>
<footer class="site-footer">
    <div class="footer-inner"><a class="site-brand footer-brand" href="#" aria-disabled="true" tabindex="-1"><span class="brand-emblem">PTIT</span><span class="brand-copy"><strong>PTIT</strong><small>CỔNG THANH TOÁN SINH VIÊN</small></span></a>
    <p>Hệ thống thông tin quản lý thanh toán học phí &amp; phí dịch vụ sinh viên</p><span class="copyright">© PTIT · Cổng thông tin sinh viên</span></div>
</footer>
<script src="${pageContext.request.contextPath}/assets/js/portal-home.js"></script>
</body>
</html>