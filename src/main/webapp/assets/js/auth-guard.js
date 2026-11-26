(function () {
    // Server-side AuthFilter handles session validation and role authorization.
    document.addEventListener('DOMContentLoaded', function () {
        document.documentElement.classList.remove('auth-pending');
        document.body && document.body.classList.remove('auth-pending');
    });
})();
