(function () {
    var form = document.getElementById('login-form');
    var error = document.getElementById('login-api-error');
    var account = document.getElementById('account');
    var token = window.bt10Auth.getToken();

    function showError(message) { error.textContent = message; error.hidden = false; }
    function clearError() { error.hidden = true; error.textContent = ''; }
    function logout() {
        window.bt10Auth.revoke().catch(function () {}).then(function () {
        token = null;
        account.hidden = true;
        form.hidden = false;
        });
    }
    function loadAccount() {
        return window.bt10Auth.request('/users/me')
            .then(function (response) {
                if (!response.ok) throw new Error('Phiên đăng nhập đã hết hạn.');
                return response.json();
            }).then(function (user) {
                document.getElementById('welcome').textContent = 'Xin chào, ' + user.fullName + ' (' + user.email + ')';
                document.getElementById('role').textContent = 'Vai trò: ' + user.role;
                form.hidden = true;
                account.hidden = false;
                clearError();
            });
    }

    form.addEventListener('submit', function (event) {
        event.preventDefault();
        clearError();
        var button = form.querySelector('.submit-button');
        button.disabled = true;
        fetch('auth/login', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json', Accept: 'application/json' },
            body: JSON.stringify({ email: form.elements.email.value.trim(), password: form.elements.password.value })
        }).then(function (response) {
            if (!response.ok) throw new Error(response.status === 401 ? 'Email hoặc mật khẩu không đúng.' : 'Không thể đăng nhập lúc này.');
            return response.json();
        }).then(function (data) {
            token = data.token;
            window.bt10Auth.save(data);
            form.elements.password.value = '';
            return loadAccount().then(function () { window.location.assign('/'); });
        }).catch(function (cause) {
            logout();
            showError(cause.message || 'Không thể kết nối máy chủ.');
        }).finally(function () { button.disabled = false; });
    });

    document.getElementById('toggle-password').addEventListener('click', function () {
        var field = form.elements.password;
        var visible = field.type === 'password';
        field.type = visible ? 'text' : 'password';
        this.textContent = visible ? 'Ẩn' : 'Hiện';
        this.setAttribute('aria-label', (visible ? 'Ẩn' : 'Hiện') + ' mật khẩu');
    });
    document.getElementById('logout').addEventListener('click', logout);
    if (token) loadAccount().catch(function () { logout(); });
})();
