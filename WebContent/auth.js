
// Check whether a user is logged in.
var loginLink = document.getElementById('loginLink');

if (loginLink) {
    fetch('whoami')
        .then(function (response) {
            // GitHub Pages cannot run the WhoAmIServlet.
            if (!response.ok) {
                return '';
            }
            return response.text();
        })
        .then(function (name) {
            name = name.trim();

            if (name !== '' && name.length < 100 && !name.includes('<')) {
                loginLink.textContent = 'Logout (' + name + ')';
                loginLink.href = 'logout';
            } else {
                loginLink.textContent = 'Login';
                loginLink.href = 'login';
            }
        })
        .catch(function () {
            loginLink.textContent = 'Login';
            loginLink.href = 'login';
        });
}
