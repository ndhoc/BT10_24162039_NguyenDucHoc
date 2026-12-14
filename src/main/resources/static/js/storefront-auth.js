(function () {
    var token = window.bt10Auth.getToken();
    if (!token) return;
    window.bt10Auth.request('/users/me')
        .then(function (response) {
            if (!response.ok) throw new Error('expired');
            return response.json();
        }).then(function (user) {
            var login = document.getElementById('nav-login');
            var register = document.getElementById('nav-register');
            var account = document.getElementById('nav-account');
            var logout = document.getElementById('nav-logout');
            var heroLogin = document.getElementById('hero-login');
            if (login) login.hidden = true;
            if (register) register.hidden = true;
            if (account) { account.textContent = user.fullName + ' · ' + user.role; account.hidden = false; }
            if (logout) {
                logout.hidden = false;
                logout.addEventListener('click', function () {
                    window.bt10Auth.revoke().catch(function () {}).then(function () { window.location.reload(); });
                });
            }
            if (heroLogin) heroLogin.hidden = true;
        }).catch(function () { window.bt10Auth.clear(); });
})();
