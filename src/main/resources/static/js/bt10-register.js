(function () {
    var form = document.getElementById('register-form');
    var error = document.getElementById('register-error');
    var button = form.querySelector('.submit-button');

    function showError(message) {
        error.textContent = message;
        error.hidden = false;
    }

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        error.hidden = true;
        var name = form.elements.fullName.value.trim();
        var email = form.elements.email.value.trim();
        var password = form.elements.password.value;
        if (!name) { showError('Vui lòng nhập họ và tên.'); return; }
        if (password !== form.elements.confirmPassword.value) {
            showError('Mật khẩu xác nhận không khớp.');
            form.elements.confirmPassword.focus();
            return;
        }
        button.disabled = true;
        fetch('/auth/signup', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
            body: JSON.stringify({ email: email, fullName: name, password: password })
        }).then(function (response) {
            if (!response.ok) throw new Error(response.status === 409
                ? 'Email này đã được đăng ký. Hãy dùng email khác hoặc đăng nhập.'
                : response.status === 400 ? 'Thông tin chưa hợp lệ. Vui lòng kiểm tra lại.'
                : 'Không thể đăng ký lúc này. Vui lòng thử lại.');
            return fetch('/auth/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
                body: JSON.stringify({ email: email, password: password })
            });
        }).then(function (response) {
            if (!response.ok) throw new Error('Tài khoản đã tạo. Hãy mở trang đăng nhập để tiếp tục.');
            return response.json();
        }).then(function (data) {
            window.bt10Auth.save(data);
            window.location.assign('/');
        }).catch(function (cause) {
            showError(cause.message || 'Không thể kết nối máy chủ.');
            button.disabled = false;
        });
    });

    document.querySelectorAll('.toggle-password').forEach(function (toggle) {
        toggle.addEventListener('click', function () {
            var field = document.getElementById(toggle.getAttribute('aria-controls'));
            var visible = field.type === 'password';
            field.type = visible ? 'text' : 'password';
            toggle.textContent = visible ? 'Ẩn' : 'Hiện';
            toggle.setAttribute('aria-label', (visible ? 'Ẩn' : 'Hiện') + ' mật khẩu');
        });
    });
})();
