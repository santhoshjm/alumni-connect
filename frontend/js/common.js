/*
    common.js
    Alumni Connect Portal
    Connects all forms to the Spring Boot backend at http://localhost:8081
*/

const API_BASE = window.location.origin && window.location.origin.startsWith('http') ? window.location.origin : 'http://localhost:8081';

// Global Fetch Interceptor to inject JWT token automatically
const originalFetch = window.fetch;
window.fetch = function (url, options) {
    options = options || {};
    options.headers = options.headers || {};
    
    const token = localStorage.getItem('token');
    if (token && !options.headers['Authorization']) {
        options.headers['Authorization'] = 'Bearer ' + token;
    }
    
    return originalFetch(url, options);
};

/* ==============================================
   NAVIGATION - Dynamic navigation builder
   ============================================== */
function adjustNavigation() {
    var navContainer = document.querySelector('.main-nav .container');
    if (!navContainer) return;

    var userType = localStorage.getItem('userType');
    var navLinksHtml = '';

    if (userType === 'student') {
        navLinksHtml = 
            '<li><a href="index.html">Home</a></li>' +
            '<li><a href="student-dashboard.html">Dashboard</a></li>' +
            '<li><a href="search-alumni.html">Search Alumni</a></li>' +
            '<li><a href="feed.html">Alumni Feed</a></li>' +
            '<li><a href="mentor-request.html">Mentor Requests</a></li>' +
            '<li><a href="placement-posts.html">Placements</a></li>' +
            '<li><a href="profile.html">Profile</a></li>' +
            '<li><a href="chat.html">Chat</a></li>' +
            '<li><a href="index.html" onclick="localStorage.clear();">Logout</a></li>';
    } else if (userType === 'alumni') {
        navLinksHtml = 
            '<li><a href="index.html">Home</a></li>' +
            '<li><a href="alumni-dashboard.html">Dashboard</a></li>' +
            '<li><a href="feed.html">Alumni Feed</a></li>' +
            '<li><a href="placement-posts.html">Placement Posts</a></li>' +
            '<li><a href="profile.html">Profile</a></li>' +
            '<li><a href="chat.html">Chat</a></li>' +
            '<li><a href="index.html" onclick="localStorage.clear();">Logout</a></li>';
    } else if (userType === 'admin') {
        navLinksHtml = 
            '<li><a href="index.html">Home</a></li>' +
            '<li><a href="admin-dashboard.html">Admin Dashboard</a></li>' +
            '<li><a href="index.html" onclick="localStorage.clear();">Logout</a></li>';
    } else {
        navLinksHtml = 
            '<li><a href="index.html">Home</a></li>' +
            '<li><a href="student-login.html">Student Login</a></li>' +
            '<li><a href="alumni-login.html">User Login</a></li>';
    }

    navContainer.innerHTML = '<ul class="nav-links">' + navLinksHtml + '</ul>';
    setActiveNavLink();
}

function setActiveNavLink() {
    var currentPage = window.location.pathname.split('/').pop();
    if (!currentPage || currentPage === '') {
        currentPage = 'index.html';
    }
    var navLinks = document.querySelectorAll('.nav-links a');
    navLinks.forEach(function (link) {
        var linkPage = link.getAttribute('href');
        if (linkPage === currentPage) {
            link.classList.add('active');
        } else {
            link.classList.remove('active');
        }
    });
}

/* ==============================================
   FORM HELPERS
   ============================================== */
function isEmpty(value) { return value.trim() === ''; }

function isValidEmail(email) {
    return /^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email);
}

function isValidPassword(password) { return password.length >= 6; }

function isValidPhone(phone) { return /^\d{10}$/.test(phone); }

// Show error style and helper message below input fields
function showError(fieldId, message) {
    var field = document.getElementById(fieldId);
    var errorEl = document.getElementById(fieldId + '-error');
    if (field) field.style.borderColor = '#c53030';
    if (errorEl) { errorEl.textContent = message; errorEl.style.display = 'block'; }
}

function clearError(fieldId) {
    var field = document.getElementById(fieldId);
    var errorEl = document.getElementById(fieldId + '-error');
    if (field) field.style.borderColor = '#D1D5DB';
    if (errorEl) errorEl.style.display = 'none';
}

function clearAllErrors(formId) {
    var form = document.getElementById(formId);
    if (!form) return;
    form.querySelectorAll('input, select, textarea').forEach(function (input) {
        input.style.borderColor = '#D1D5DB';
    });
    form.querySelectorAll('.error-msg').forEach(function (el) {
        el.style.display = 'none';
    });
}

function showAlert(alertId, type, message) {
    var alertEl = document.getElementById(alertId);
    if (!alertEl) return;
    alertEl.classList.remove('alert-success', 'alert-error');
    alertEl.classList.add('alert-' + type);
    if (message) alertEl.textContent = message;
    alertEl.style.display = 'block';
    setTimeout(function () { alertEl.style.display = 'none'; }, 4000);
}

function setLoading(btn, loading) {
    if (loading) {
        btn.disabled = true;
        btn.dataset.original = btn.textContent;
        btn.textContent = 'Please wait...';
    } else {
        btn.disabled = false;
        btn.textContent = btn.dataset.original || btn.textContent;
    }
}

/* ==============================================
   STUDENT LOGIN — Calls POST /students/login
   ============================================== */
function validateStudentLogin() {
    var email    = document.getElementById('email').value;
    var password = document.getElementById('password').value;
    var isValid  = true;

    clearAllErrors('student-login-form');

    if (isEmpty(email)) {
        showError('email', 'Email is required.'); isValid = false;
    } else if (!isValidEmail(email)) {
        showError('email', 'Enter a valid email address.'); isValid = false;
    }

    if (isEmpty(password)) {
        showError('password', 'Password is required.'); isValid = false;
    }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#student-login-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/students/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email, password: password })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        setLoading(submitBtn, false);
        if (result.status === 200) {
            localStorage.setItem('token',       result.data.token);
            localStorage.setItem('studentId',   result.data.id);
            localStorage.setItem('studentName', result.data.name);
            localStorage.setItem('studentDept', result.data.department || '');
            localStorage.setItem('studentYear', result.data.extra || '');
            localStorage.setItem('userType',    'student');
            window.location.href = 'student-dashboard.html';
        } else {
            showAlert('login-alert', 'error', result.data.message || 'Invalid email or password.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        showAlert('login-alert', 'error', 'Cannot connect to server. Make sure the backend is running.');
    });

    return false;
}

/* ==============================================
   STUDENT REGISTER — Calls POST /students/register
   ============================================== */
function validateStudentRegister() {
    var name       = document.getElementById('name').value;
    var email      = document.getElementById('email').value;
    var password   = document.getElementById('password').value;
    var department = document.getElementById('department').value;
    var year       = document.getElementById('year').value;
    var phone      = document.getElementById('phone').value;
    var isValid    = true;

    clearAllErrors('student-register-form');

    if (isEmpty(name))       { showError('name', 'Name is required.'); isValid = false; }
    if (isEmpty(email))      { showError('email', 'Email is required.'); isValid = false; }
    else if (!isValidEmail(email)) { showError('email', 'Enter a valid email address.'); isValid = false; }
    if (isEmpty(password))   { showError('password', 'Password is required.'); isValid = false; }
    else if (!isValidPassword(password)) { showError('password', 'Password must be at least 6 characters.'); isValid = false; }
    if (isEmpty(department)) { showError('department', 'Please select a department.'); isValid = false; }
    if (isEmpty(year))       { showError('year', 'Please select your year.'); isValid = false; }
    if (isEmpty(phone))      { showError('phone', 'Phone number is required.'); isValid = false; }
    else if (!isValidPhone(phone)) { showError('phone', 'Enter a valid 10-digit phone number.'); isValid = false; }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#student-register-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/students/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: name, email: email, password: password,
            department: department, year: year, phone: phone, skills: '', about: ''
        })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        setLoading(submitBtn, false);
        if (result.status === 201) {
            alert('Registration successful! Please login.');
            window.location.href = 'student-login.html';
        } else {
            showAlert('register-alert', 'error', result.data.message || 'Registration failed.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        alert('Cannot connect to server. Make sure the backend is running.');
    });

    return false;
}

/* ==============================================
   ALUMNI LOGIN — Calls POST /alumni/login
   ============================================== */
function validateAlumniLogin() {
    var email    = document.getElementById('email').value;
    var password = document.getElementById('password').value;
    var isValid  = true;

    clearAllErrors('alumni-login-form');

    if (isEmpty(email)) {
        showError('email', 'Email is required.'); isValid = false;
    } else if (!isValidEmail(email)) {
        showError('email', 'Enter a valid email address.'); isValid = false;
    }

    if (isEmpty(password)) {
        showError('password', 'Password is required.'); isValid = false;
    }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#alumni-login-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/alumni/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email, password: password })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        setLoading(submitBtn, false);
        if (result.status === 200) {
            localStorage.setItem('token',         result.data.token);
            localStorage.setItem('alumniId',      result.data.id);
            localStorage.setItem('alumniName',    result.data.name);
            localStorage.setItem('alumniCompany', result.data.extra || '');
            localStorage.setItem('alumniDept',    result.data.department || '');
            localStorage.setItem('userType',      'alumni');
            window.location.href = 'alumni-dashboard.html';
        } else {
            showAlert('login-alert', 'error', result.data.message || 'Invalid email or password.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        showAlert('login-alert', 'error', 'Cannot connect to server. Make sure the backend is running.');
    });

    return false;
}

/* ==============================================
   ALUMNI REGISTER — Calls POST /alumni/register
   ============================================== */
function validateAlumniRegister() {
    var name        = document.getElementById('name').value;
    var email       = document.getElementById('email').value;
    var password    = document.getElementById('password').value;
    var company     = document.getElementById('company').value;
    var designation = document.getElementById('designation').value;
    var experience  = document.getElementById('experience').value;
    var department  = document.getElementById('department').value;
    var gradYear    = document.getElementById('grad-year').value;
    var isValid     = true;

    clearAllErrors('alumni-register-form');

    if (isEmpty(name))        { showError('name', 'Name is required.'); isValid = false; }
    if (isEmpty(email))       { showError('email', 'Email is required.'); isValid = false; }
    else if (!isValidEmail(email)) { showError('email', 'Enter a valid email address.'); isValid = false; }
    if (isEmpty(password))    { showError('password', 'Password is required.'); isValid = false; }
    else if (!isValidPassword(password)) { showError('password', 'Password must be at least 6 characters.'); isValid = false; }
    if (isEmpty(company))     { showError('company', 'Company name is required.'); isValid = false; }
    if (isEmpty(designation)) { showError('designation', 'Designation is required.'); isValid = false; }
    if (isEmpty(experience))  { showError('experience', 'Experience is required.'); isValid = false; }
    if (isEmpty(department))  { showError('department', 'Please select a department.'); isValid = false; }
    if (isEmpty(gradYear))    { showError('grad-year', 'Year of graduation is required.'); isValid = false; }
    else if (gradYear < 1990 || gradYear > 2026) {
        showError('grad-year', 'Enter a valid year between 1990 and 2026.'); isValid = false;
    }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#alumni-register-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/alumni/register', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name: name, email: email, password: password,
            company: company, designation: designation,
            experience: experience, department: department,
            batch: gradYear, skills: '', about: '', phone: ''
        })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        setLoading(submitBtn, false);
        if (result.status === 201) {
            alert('Registration successful! Please login.');
            window.location.href = 'alumni-login.html';
        } else {
            showAlert('register-alert', 'error', result.data.message || 'Registration failed.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        alert('Cannot connect to server. Make sure the backend is running.');
    });

    return false;
}

/* ==============================================
   ADMIN LOGIN — Calls POST /admin/login
   ============================================== */
function validateAdminLogin() {
    var email    = document.getElementById('email').value;
    var password = document.getElementById('password').value;
    var isValid  = true;

    clearAllErrors('admin-login-form');

    if (isEmpty(email)) {
        showError('email', 'Email is required.'); isValid = false;
    } else if (!isValidEmail(email)) {
        showError('email', 'Enter a valid email address.'); isValid = false;
    }

    if (isEmpty(password)) {
        showError('password', 'Password is required.'); isValid = false;
    }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#admin-login-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/admin/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ email: email, password: password })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        setLoading(submitBtn, false);
        if (result.status === 200) {
            localStorage.setItem('token',     result.data.token);
            localStorage.setItem('adminId',   result.data.id);
            localStorage.setItem('adminName', result.data.name);
            localStorage.setItem('userType',  'admin');
            window.location.href = 'admin-dashboard.html';
        } else {
            showAlert('login-alert', 'error', result.data.message || 'Invalid admin credentials.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        showAlert('login-alert', 'error', 'Cannot connect to server.');
    });

    return false;
}

/* ==============================================
   SEARCH ALUMNI — Filters the static table by keyword
   (Live search from backend happens in search-alumni.js)
   ============================================== */
function searchAlumni() {
    var keyword = document.getElementById('search-input').value.toLowerCase();
    var rows    = document.querySelectorAll('#alumni-table tbody tr');
    rows.forEach(function (row) {
        row.style.display = row.textContent.toLowerCase().includes(keyword) ? '' : 'none';
    });
}

/* ==============================================
   PROFILE FORM VALIDATION — Calls PUT /students/{id}
   ============================================== */
function validateProfile() {
    var name  = document.getElementById('profile-name').value;
    var email = document.getElementById('profile-email').value;
    var isValid = true;

    clearAllErrors('profile-form');

    if (isEmpty(name))  { showError('profile-name', 'Name is required.'); isValid = false; }
    if (isEmpty(email)) { showError('profile-email', 'Email is required.'); isValid = false; }
    else if (!isValidEmail(email)) { showError('profile-email', 'Enter a valid email.'); isValid = false; }

    if (!isValid) return false;

    var studentId = localStorage.getItem('studentId');
    if (!studentId) {
        alert('Session expired. Please login again.');
        window.location.href = 'student-login.html';
        return false;
    }

    var submitBtn = document.querySelector('#profile-form button[type="submit"]');
    setLoading(submitBtn, true);

    fetch(API_BASE + '/students/' + studentId, {
        method: 'PUT',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            name:       name,
            email:      email,
            department: document.getElementById('profile-department').value,
            year:       document.getElementById('profile-year').value,
            skills:     document.getElementById('profile-skills').value,
            about:      document.getElementById('profile-about').value,
            password:   ''
        })
    })
    .then(function (res) {
        setLoading(submitBtn, false);
        if (res.ok) {
            showAlert('profile-alert', 'success', 'Profile updated successfully.');
        } else {
            showAlert('profile-alert', 'error', 'Failed to update profile.');
        }
    })
    .catch(function () {
        setLoading(submitBtn, false);
        showAlert('profile-alert', 'error', 'Cannot connect to server.');
    });

    return false;
}

/* ==============================================
   INIT
   ============================================== */
document.addEventListener('DOMContentLoaded', function () {
    adjustNavigation();

    var welcomeName = document.getElementById('alumni-welcome-name');
    var welcomeDept = document.getElementById('alumni-welcome-dept');
    var welcomeYear = document.getElementById('alumni-welcome-year');

    var userType = localStorage.getItem('userType');
    if (userType === 'student') {
        if (welcomeName) welcomeName.textContent = localStorage.getItem('studentName') || 'Student';
        if (welcomeDept) welcomeDept.textContent = localStorage.getItem('studentDept') || 'CSE';
        if (welcomeYear) {
            var yr = localStorage.getItem('studentYear') || '3';
            if (yr === '1') yr = '1st';
            else if (yr === '2') yr = '2nd';
            else if (yr === '3') yr = '3rd';
            else if (yr === '4') yr = '4th';
            welcomeYear.textContent = yr;
        }
    }
    
    // Load notifications if the element exists
    loadNotifications();
});

function loadNotifications() {
    var notificationsList = document.getElementById('notifications-list');
    if (!notificationsList) return;

    var userType = localStorage.getItem('userType');
    var userId = userType === 'student' ? localStorage.getItem('studentId') : localStorage.getItem('alumniId');
    if (!userId || !userType) return;

    // Fetch both notifications and college events parallelly
    Promise.all([
        fetch(API_BASE + '/notifications?userId=' + userId + '&role=' + userType.toUpperCase()).then(res => res.json()),
        fetch(API_BASE + '/events').then(res => res.json())
    ])
    .then(results => {
        var notifications = results[0];
        var events = results[1];

        if (notifications.length === 0 && events.length === 0) {
            notificationsList.innerHTML = '<li style="padding: 10px; border-bottom: 1px solid #eee; color: #666; font-size: 0.9rem;"><i class="fas fa-check-circle" style="color: #2F855A; margin-right: 8px;"></i>No announcements or alerts at this time.</li>';
            return;
        }

        notificationsList.innerHTML = '';
        
        // Render college announcements (Events)
        events.forEach(e => {
            var li = document.createElement('li');
            li.style.padding = '10px';
            li.style.borderBottom = '1px solid #eee';
            li.style.fontSize = '0.9rem';
            li.style.color = '#2D3748';
            li.style.backgroundColor = '#FFFDF5'; // highlight event announcements
            li.innerHTML = '<i class="fas fa-bullhorn" style="color: #DD6B20; margin-right: 8px;"></i> <strong>CAMPUS EVENT: ' + e.title + '</strong> - ' + e.description + ' (Date: ' + e.date + ' | Location: ' + e.location + ')';
            notificationsList.appendChild(li);
        });

        // Render notifications (alert messages)
        notifications.forEach(n => {
            var li = document.createElement('li');
            li.style.padding = '10px';
            li.style.borderBottom = '1px solid #eee';
            li.style.fontSize = '0.9rem';
            li.style.color = '#333';
            
            var icon = '<i class="fas fa-bell" style="color: #4A5568; margin-right: 8px;"></i>';
            if (n.type === 'FOLLOW_REQUEST') icon = '<i class="fas fa-user-plus" style="color: #2B6CB0; margin-right: 8px;"></i>';
            else if (n.type === 'FOLLOW_ACCEPT') icon = '<i class="fas fa-user-check" style="color: #2F855A; margin-right: 8px;"></i>';
            else if (n.type === 'NEW_JOB') icon = '<i class="fas fa-briefcase" style="color: #D69E2E; margin-right: 8px;"></i>';
            else if (n.type === 'EVENT') icon = '<i class="fas fa-calendar-alt" style="color: #ED8936; margin-right: 8px;"></i>';

            li.innerHTML = icon + ' <strong>' + n.title + '</strong>: ' + n.message;
            notificationsList.appendChild(li);
        });
    })
    .catch(err => {
        console.log('Failed to load announcements:', err);
    });
}
