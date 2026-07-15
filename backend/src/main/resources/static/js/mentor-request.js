/*
    mentor-request.js
    Alumni Connect Portal
    Loads student's sent mentorship requests from the backend API.
*/

// API_BASE is resolved globally from common.js

function loadStudentRequests() {
    var studentId = localStorage.getItem('studentId');
    if (!studentId) {
        alert('Please login as a student to view your requests.');
        window.location.href = 'student-login.html';
        return;
    }

    fetch(API_BASE + '/requests/student/' + studentId)
        .then(function (res) { return res.json(); })
        .then(function (requests) {
            var tbody = document.querySelector('.data-table tbody');
            if (!tbody) return;

            if (requests.length === 0) {
                tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;color:#888;">You have not sent any mentor requests yet.</td></tr>';
                return;
            }

            tbody.innerHTML = '';
            requests.forEach(function (req, index) {
                var row = document.createElement('tr');
                row.innerHTML =
                    '<td style="color:#999">' + (index + 1) + '</td>' +
                    '<td><strong>' + req.alumni.name + '</strong></td>' +
                    '<td>' + (req.alumni.company     || '-') + '</td>' +
                    '<td>' + (req.alumni.designation || '-') + '</td>' +
                    '<td>' + (req.alumni.department  || '-') + '</td>' +
                    '<td>' + (req.requestDate        || '-') + '</td>' +
                    '<td><span class="status-badge status-' + req.status.toLowerCase() + '">' + req.status + '</span></td>';
                tbody.appendChild(row);
            });
        })
        .catch(function () {
            var tbody = document.querySelector('.data-table tbody');
            if (tbody) {
                tbody.innerHTML = '<tr><td colspan="7" style="text-align:center;color:#c53030;">Cannot connect to server to fetch requests.</td></tr>';
            }
        });
}

document.addEventListener('DOMContentLoaded', function () {
    loadStudentRequests();
});
