// Shows "Logout (Name)" in the navbar when a user is logged in.
// It asks the WhoAmIServlet: the reply is the user's name, or empty text if nobody is logged in.
var loginLink = document.getElementById('loginLink');

if (loginLink) {
  fetch('whoami')
    .then(function (response) { return response.text(); })
    .then(function (name) {
      if (name !== '') {
        loginLink.textContent = 'Logout (' + name + ')';
        loginLink.href = 'logout';
      }
    })
    .catch(function () { /* server not reachable: keep the Login link */ });
}
