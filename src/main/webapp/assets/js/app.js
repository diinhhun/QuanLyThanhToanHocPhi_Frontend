// System Application Helpers and Real Backend API Integration

function vnd(n) {
    return new Intl.NumberFormat('vi-VN').format(Number(n || 0)) + ' ₫';
}

function escapeHtml(s) {
    return String(s ?? '').replace(/[&<>"']/g, c => ({
        '&': '&amp;',
        '<': '&lt;',
        '>': '&gt;',
        '"': '&quot;',
        "'": '&#39;'
    }[c]));
}

function showToast(message, duration) {
    const t = document.getElementById('toast');
    if (!t) return;
    t.textContent = message;
    t.classList.add('show');
    clearTimeout(window.__toastTimer);
    window.__toastTimer = setTimeout(() => t.classList.remove('show'), typeof duration === 'number' ? duration : 2800);
}

document.addEventListener('DOMContentLoaded', () => {
    // 1. Handle Login Form via Backend API
    const loginForm = document.getElementById('loginForm');
    if (loginForm) {
        loginForm.addEventListener('submit', async (e) => {
            e.preventDefault();
            const usernameInput = document.getElementById('loginUser');
            const passwordInput = document.getElementById('loginPassword');
            const username = usernameInput ? usernameInput.value.trim() : '';
            const password = passwordInput ? passwordInput.value : '';
            const error = document.getElementById('loginError');
            const submitBtn = document.getElementById('btnLoginSubmit') || loginForm.querySelector('button[type="submit"]');

            const showError = (msg) => {
                if (error) {
                    error.textContent = msg;
                    error.style.display = 'block';
                    error.hidden = false;
                }
            };
            const hideError = () => {
                if (error) {
                    error.textContent = '';
                    error.style.display = 'none';
                    error.hidden = true;
                }
            };

            hideError();

            if (!username || !password) {
                showError('Vui lòng nhập tên đăng nhập và mật khẩu.');
                return;
            }

            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.dataset.originalText = submitBtn.textContent;
                submitBtn.textContent = 'ĐANG ĐĂNG NHẬP...';
            }

            try {
                const apiBase = (window.CONTEXT_PATH !== undefined ? window.CONTEXT_PATH : '') + '/api/auth/login';
                const res = await fetch(apiBase, {
                    method: 'POST',
                    headers: { 'Content-Type': 'application/json' },
                    body: JSON.stringify({ username, password })
                });
                const result = await res.json();

                if (result.success) {
                    const next = new URLSearchParams(location.search).get('next');
                    let targetUrl = result.data.redirectUrl || 'fees.jsp';
                    if (next && !next.includes('login') && !next.includes('logout') && !next.includes('profile')) {
                        const role = result.data.role;
                        if (role === 'admin' && next.includes('accounts')) {
                            targetUrl = next;
                        } else if (role === 'staff' && next.includes('support-staff')) {
                            targetUrl = next;
                        } else if (role === 'student' && !next.includes('accounts') && !next.includes('support-staff')) {
                            targetUrl = next;
                        }
                    }
                    const ctx = window.CONTEXT_PATH !== undefined ? window.CONTEXT_PATH : '';
                    const finalUrl = (ctx ? ctx + '/' : '') + targetUrl.replace(/^\//, '');
                    location.href = finalUrl;
                } else {
                    showError(result.message || 'Tên đăng nhập hoặc mật khẩu không chính xác.');
                    if (submitBtn) {
                        submitBtn.disabled = false;
                        submitBtn.textContent = submitBtn.dataset.originalText || 'ĐĂNG NHẬP HỆ THỐNG';
                    }
                }
            } catch (err) {
                console.error('Login error:', err);
                showError('Lỗi kết nối máy chủ. Vui lòng thử lại sau.');
                if (submitBtn) {
                    submitBtn.disabled = false;
                    submitBtn.textContent = submitBtn.dataset.originalText || 'ĐĂNG NHẬP HỆ THỐNG';
                }
            }
        });
    }

    // 2. Sidebar active page highlight & mobile menu
    const activePage = document.body.dataset.page;
    if (activePage) {
        document.querySelectorAll('.nav-link[data-page]').forEach(a => {
            a.classList.toggle('active', a.dataset.page === activePage);
        });
    }

    const menu = document.getElementById('mobileMenu');
    const side = document.getElementById('sidebar');
    const overlay = document.getElementById('sidebarOverlay');
    if (menu && side && overlay) {
        menu.addEventListener('click', () => {
            side.classList.toggle('open');
            overlay.classList.toggle('show');
        });
        overlay.addEventListener('click', () => {
            side.classList.remove('open');
            overlay.classList.remove('show');
        });
    }
});
