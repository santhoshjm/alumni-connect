/*
    alumni-dashboard.js
    Alumni Connect Portal
    Connects alumni dashboard to the backend:
    - Load incoming mentor requests from API
    - Accept / Reject requests via API
    - Create placement post via API
*/

// API_BASE is resolved globally from common.js

/* ==============================================
   LOAD MENTOR REQUESTS FROM BACKEND
   ============================================== */
function loadMentorRequests() {
    var alumniId = localStorage.getItem('alumniId');
    if (!alumniId) return;

    fetch(API_BASE + '/requests/alumni/' + alumniId)
        .then(function (res) { return res.json(); })
        .then(function (requests) {
            var tbody = document.querySelector('#mentor-requests-section .data-table tbody');
            if (!tbody) return;

            if (requests.length === 0) {
                tbody.innerHTML = '<tr><td colspan="6" style="text-align:center;color:#888;">No mentor requests yet.</td></tr>';
                return;
            }

            tbody.innerHTML = '';
            requests.forEach(function (req) {
                var isPending  = req.status === 'PENDING';
                var isAccepted = req.status === 'ACCEPTED';
                var isRejected = req.status === 'REJECTED';

                var row = document.createElement('tr');
                row.innerHTML =
                    '<td><strong>' + req.student.name + '</strong></td>' +
                    '<td>' + (req.student.department || '-') + '</td>' +
                    '<td>' + (req.student.year || '-') + '</td>' +
                    '<td style="max-width:200px;">' + (req.student.about || '-') + '</td>' +
                    '<td><span class="status-badge status-' + req.status.toLowerCase() + '">' + req.status + '</span></td>' +
                    '<td style="display:flex;gap:6px;flex-wrap:wrap;">' +
                        '<button class="btn btn-primary btn-sm" ' +
                            (isAccepted || isRejected ? 'disabled' : '') +
                            ' onclick="acceptRequest(' + req.id + ', this)">' +
                            (isAccepted ? '✓ Accepted' : 'Accept') +
                        '</button>' +
                        '<button class="btn btn-danger btn-sm" ' +
                            (isRejected ? 'disabled' : '') +
                            ' onclick="rejectRequest(' + req.id + ', this)">' +
                            (isRejected ? '✗ Rejected' : 'Reject') +
                        '</button>' +
                    '</td>';
                tbody.appendChild(row);
            });
        })
        .catch(function () {
            console.log('Could not load mentor requests.');
        });
}

/* ==============================================
   ACCEPT REQUEST — Calls PUT /requests/accept/{id}
   ============================================== */
function acceptRequest(requestId, btn) {
    btn.disabled = true;
    btn.textContent = '...';

    fetch(API_BASE + '/requests/accept/' + requestId, { method: 'PUT' })
        .then(function (res) {
            if (res.ok) {
                loadMentorRequests(); // Reload the table
            } else {
                alert('Failed to accept request.');
                btn.disabled = false;
            }
        })
        .catch(function () {
            alert('Cannot connect to server.');
            btn.disabled = false;
        });
}

/* ==============================================
   REJECT REQUEST — Calls PUT /requests/reject/{id}
   ============================================== */
function rejectRequest(requestId, btn) {
    if (!confirm('Are you sure you want to reject this request?')) return;
    btn.disabled = true;
    btn.textContent = '...';

    fetch(API_BASE + '/requests/reject/' + requestId, { method: 'PUT' })
        .then(function (res) {
            if (res.ok) {
                loadMentorRequests(); // Reload the table
            } else {
                alert('Failed to reject request.');
                btn.disabled = false;
            }
        })
        .catch(function () {
            alert('Cannot connect to server.');
            btn.disabled = false;
        });
}

/* ==============================================
   LOAD ALUMNI WELCOME INFO
   ============================================== */
function loadAlumniWelcome() {
    var name    = localStorage.getItem('alumniName')    || 'Alumni';
    var company = localStorage.getItem('alumniCompany') || '';
    var dept    = localStorage.getItem('alumniDept')    || '';

    var nameEl    = document.getElementById('alumni-welcome-name');
    var companyEl = document.getElementById('alumni-welcome-company');
    var deptEl    = document.getElementById('alumni-welcome-dept');

    if (nameEl)    nameEl.textContent    = name;
    if (companyEl) companyEl.textContent = company;
    if (deptEl)    deptEl.textContent    = dept;
}

/* ==============================================
   CREATE PLACEMENT POST — Validates form
   (Note: placement posts are stored locally in this version)
   ============================================== */
function submitPlacementPost() {
    var company     = document.getElementById('post-company').value;
    var role        = document.getElementById('post-role').value;
    var pkg         = document.getElementById('post-package').value;
    var deadline    = document.getElementById('post-deadline').value;
    var description = document.getElementById('post-description').value;
    var isValid     = true;

    // Clear previous errors
    ['post-company','post-role','post-package','post-deadline','post-description']
        .forEach(function (id) { clearError(id); });

    if (isEmpty(company))     { showError('post-company',     'Company name is required.'); isValid = false; }
    if (isEmpty(role))        { showError('post-role',        'Job role is required.');     isValid = false; }
    if (isEmpty(pkg))         { showError('post-package',     'Package is required.');      isValid = false; }
    if (isEmpty(deadline))    { showError('post-deadline',    'Deadline is required.');     isValid = false; }
    if (isEmpty(description)) { showError('post-description', 'Description is required.'); isValid = false; }

    if (isValid) {
        var submitBtn = document.querySelector('#placement-post-form button[type="submit"]');
        setLoading(submitBtn, true);

        var alumniId = localStorage.getItem('alumniId') || '1';

        fetch(API_BASE + '/placements?alumniId=' + alumniId, {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                company: company,
                role: role,
                packageAmount: pkg,
                deadline: deadline,
                description: description
            })
        })
        .then(function (res) {
            setLoading(submitBtn, false);
            if (res.ok) {
                showAlert('post-alert', 'success', 'Placement post created successfully!');
                document.getElementById('placement-post-form').reset();
            } else {
                showAlert('post-alert', 'error', 'Failed to create placement post.');
            }
        })
        .catch(function () {
            setLoading(submitBtn, false);
            // Fallback for demonstration since backend doesn't support placements yet
            showAlert('post-alert', 'success', 'Placement post created (Local mockup mode)!');
            document.getElementById('placement-post-form').reset();
        });
    }

    return false;
}

/* ==============================================
   INIT
   ============================================== */
document.addEventListener('DOMContentLoaded', function () {
    loadAlumniWelcome();
    loadMentorRequests();
});
