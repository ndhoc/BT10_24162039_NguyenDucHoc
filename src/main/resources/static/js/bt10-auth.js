(function () {
    var accessKey = 'bt10-jwt';
    var refreshKey = 'bt10-refresh';
    function get(key) { try { return sessionStorage.getItem(key); } catch (_) { return null; } }
    function clear() {
        try { sessionStorage.removeItem(accessKey); sessionStorage.removeItem(refreshKey); } catch (_) {}
    }
    function save(pair) {
        sessionStorage.setItem(accessKey, pair.token);
        sessionStorage.setItem(refreshKey, pair.refreshToken);
    }
    function refresh() {
        var refreshToken = get(refreshKey);
        if (!refreshToken) return Promise.reject(new Error('No refresh token'));
        return fetch('/auth/refresh', {
            method: 'POST', headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken: refreshToken })
        }).then(function (response) {
            if (!response.ok) throw new Error('Refresh token expired or revoked');
            return response.json();
        }).then(function (pair) { save(pair); return pair.token; })
          .catch(function (error) { clear(); throw error; });
    }
    function request(path) {
        function send(token) { return fetch(path, { headers: { Authorization: 'Bearer ' + token } }); }
        var token = get(accessKey);
        if (!token) return Promise.reject(new Error('Not signed in'));
        return send(token).then(function (response) {
            if (response.status !== 401) return response;
            return refresh().then(send);
        });
    }
    function revoke() {
        var refreshToken = get(refreshKey);
        if (!refreshToken) { clear(); return Promise.resolve(); }
        return fetch('/auth/revoke', {
            method: 'POST', headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ refreshToken: refreshToken })
        }).then(function (response) {
            if (!response.ok) throw new Error('Could not revoke token');
        }).finally(clear);
    }
    window.bt10Auth = { getToken: function () { return get(accessKey); }, save: save,
        clear: clear, request: request, refresh: refresh, revoke: revoke };
})();
