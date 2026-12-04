// Makes the Login and Register pages interactive.
// The servlets still check everything on the server; this file only adds extras:
//   show/hide password, live checks, password strength, Caps Lock warning,
//   "remember my email", demo fill, loading button and a shake on mistakes.

var form = document.getElementById('loginForm') || document.getElementById('registerForm');

if (form) {
  var isRegister = form.id === 'registerForm';
  var box = form.parentNode;
  var submitBtn = form.querySelector('button[type="submit"]');

  form.noValidate = true;   // we show our own messages instead of the browser's

  // ---------- small helpers ----------
  function field(id) { return document.getElementById(id); }

  // show a message under a field and colour the input red or green
  function setMsg(id, text, good) {
    var input = field(id);
    var msg = form.querySelector('.field-msg[data-for="' + id + '"]');
    if (!input || !msg) return;
    msg.textContent = text;
    msg.className = 'field-msg' + (good ? ' ok' : '');
    input.className = text === '' ? '' : (good ? 'good' : 'bad');
  }

  // ---------- the checks (each returns true when the field is fine) ----------
  function checkName() {
    if (field('name').value.trim() === '') { setMsg('name', 'Please enter your name.'); return false; }
    setMsg('name', '', true);
    return true;
  }

  function checkEmail() {
    var v = field('email').value.trim();
    if (v === '') { setMsg('email', 'Please enter your email.'); return false; }
    if (!/^[^@\s]+@[^@\s]+\.[^@\s]+$/.test(v)) { setMsg('email', 'That email does not look right.'); return false; }
    setMsg('email', 'Looks good', true);
    return true;
  }

  function checkPassword() {
    var v = field('password').value;
    if (v === '') { setMsg('password', 'Please enter your password.'); return false; }
    if (isRegister && v.length < 6) { setMsg('password', 'Use at least 6 characters.'); return false; }
    setMsg('password', '', true);
    return true;
  }

  function checkConfirm() {
    var v = field('confirm').value;
    if (v === '') { setMsg('confirm', 'Please repeat your password.'); return false; }
    if (v !== field('password').value) { setMsg('confirm', 'Passwords do not match.'); return false; }
    setMsg('confirm', 'Passwords match', true);
    return true;
  }

  // ---------- show / hide password ----------
  var toggles = form.querySelectorAll('.pw-toggle');
  for (var i = 0; i < toggles.length; i++) {
    toggles[i].addEventListener('click', function () {
      var input = this.parentNode.querySelector('input');
      var show = input.type === 'password';
      input.type = show ? 'text' : 'password';
      this.className = 'pw-toggle' + (show ? ' on' : '');
      this.setAttribute('aria-label', show ? 'Hide password' : 'Show password');
    });
  }

  // ---------- Caps Lock warning (login page) ----------
  var capsWarn = form.querySelector('.caps-warn');
  if (capsWarn) {
    field('password').addEventListener('keydown', function (e) {
      if (e.getModifierState) capsWarn.hidden = !e.getModifierState('CapsLock');
    });
    field('password').addEventListener('blur', function () { capsWarn.hidden = true; });
  }

  // ---------- live checks while typing ----------
  field('email').addEventListener('blur', checkEmail);
  field('email').addEventListener('input', function () { if (this.className) checkEmail(); });
  field('password').addEventListener('blur', checkPassword);

  if (isRegister) {
    field('name').addEventListener('blur', checkName);

    // password strength meter
    var meter = form.querySelector('.strength');
    var bar = form.querySelector('.strength-bar');
    var label = form.querySelector('.strength-text');

    field('password').addEventListener('input', function () {
      var p = this.value;
      var score = 0;
      if (p.length >= 6) score++;
      if (p.length >= 10) score++;
      if (/[A-Z]/.test(p) && /[a-z]/.test(p)) score++;
      if (/[0-9]/.test(p)) score++;
      if (/[^A-Za-z0-9]/.test(p)) score++;

      var levels = [
        { text: 'Too short', color: '#b00020', width: '15%' },
        { text: 'Weak',      color: '#d9480f', width: '30%' },
        { text: 'Okay',      color: '#e0a100', width: '55%' },
        { text: 'Good',      color: '#5c940d', width: '80%' },
        { text: 'Strong',    color: '#1d7a3a', width: '100%' }
      ];
      var level = levels[Math.max(0, Math.min(score - 1, 4))];
      if (p.length < 6) level = levels[0];

      meter.hidden = label.hidden = (p === '');
      bar.style.width = level.width;
      bar.style.background = level.color;
      label.textContent = level.text;
      label.style.color = level.color;

      if (field('confirm').value !== '') checkConfirm();
    });

    field('confirm').addEventListener('input', checkConfirm);
  }

  // ---------- remember my email + demo account (login page) ----------
  var remember = field('remember');
  if (remember) {
    try {
      var saved = localStorage.getItem('rhEmail');
      if (saved) { field('email').value = saved; remember.checked = true; }
    } catch (e) { /* storage blocked: just skip */ }
  }

  var demo = field('demoFill');
  if (demo) {
    demo.addEventListener('click', function () {
      field('email').value = 'demo@recipehouse.com';
      field('password').value = 'demo123';
      checkEmail();
      checkPassword();
      field('password').focus();
    });
  }

  // ---------- submit ----------
  form.addEventListener('submit', function (e) {
    var ok = true;
    if (isRegister && !checkName()) ok = false;
    if (!checkEmail()) ok = false;
    if (!checkPassword()) ok = false;
    if (isRegister && !checkConfirm()) ok = false;

    if (!ok) {
      e.preventDefault();                      // stop: something is wrong
      box.classList.remove('shake');
      void box.offsetWidth;                    // restart the animation
      box.classList.add('shake');
      return;
    }

    if (remember) {
      try {
        if (remember.checked) localStorage.setItem('rhEmail', field('email').value.trim());
        else localStorage.removeItem('rhEmail');
      } catch (err) { /* ignore */ }
    }

    submitBtn.textContent = isRegister ? 'Creating account...' : 'Logging in...';
    submitBtn.className += ' loading';
  });

  // wrong password from the server? shake the box once
  if (box.querySelector('.msg.error')) box.classList.add('shake');
}
