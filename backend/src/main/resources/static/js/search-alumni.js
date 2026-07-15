/*
    search-alumni.js
    Alumni Connect Portal
    Loads alumni list from backend and sends real mentor requests.
*/

// API_BASE is resolved globally from common.js

/* ==============================================
   LOAD ALUMNI FROM BACKEND
   ============================================== */
function loadAlumni(keyword) {
    var sortBy = document.getElementById('sort-select') ? document.getElementById('sort-select').value : 'name';
    var url = API_BASE + '/alumni?keyword=' + encodeURIComponent(keyword || '') + '&sortBy=' + sortBy;

    fetch(url)
        .then(function (res) { return res.json(); })
        .then(function (alumniList) {
            var grid = document.getElementById('alumni-grid');
            if (!grid) return;

            // Students should only see APPROVED alumni
            alumniList = alumniList.filter(function (a) {
                return a.status === 'APPROVED';
            });

            if (alumniList.length === 0) {
                grid.innerHTML = '<div style="text-align:center;color:#888;grid-column: 1 / -1;padding:40px 0;">No alumni found.</div>';
                return;
            }

            grid.innerHTML = '';
            alumniList.forEach(function (alumni) {
                var card = document.createElement('div');
                card.className = 'alumni-card';
                
                // Get initials for avatar
                var initials = alumni.name ? alumni.name.split(' ').map(function(n){return n[0];}).join('').substring(0, 2).toUpperCase() : 'A';
                
                // Build skills tags
                var skillsHtml = '';
                if (alumni.skills) {
                    var skillsArray = alumni.skills.split(',');
                    skillsArray.forEach(function(skill) {
                        var cleanSkill = skill.trim();
                        if (cleanSkill) {
                            skillsHtml += '<span class="alumni-skill-tag">' + cleanSkill + '</span>';
                        }
                    });
                } else {
                    skillsHtml = '<span style="color:#9CA3AF;font-size:0.8rem;">None specified</span>';
                }

                card.innerHTML =
                    '<div class="alumni-card-header">' +
                        '<div class="alumni-avatar">' + initials + '</div>' +
                        '<div class="alumni-info-main">' +
                            '<h3>' + alumni.name + '</h3>' +
                            '<p>' + (alumni.designation || 'Alumnus') + '</p>' +
                        '</div>' +
                    '</div>' +
                    '<div class="alumni-details">' +
                        '<div class="alumni-details-item"><i class="fas fa-building"></i> <span><strong>Company:</strong> ' + (alumni.company || 'N/A') + '</span></div>' +
                        '<div class="alumni-details-item"><i class="fas fa-graduation-cap"></i> <span><strong>Dept:</strong> ' + (alumni.department || 'N/A') + ' | <strong>Batch:</strong> ' + (alumni.batch || 'N/A') + '</span></div>' +
                    '</div>' +
                    '<div class="alumni-skills-container">' +
                        '<div class="alumni-skills-title">Skills</div>' +
                        '<div class="alumni-skills-list">' + skillsHtml + '</div>' +
                    '</div>' +
                    '<div class="alumni-card-footer">' +
                        '<span class="alumni-experience"><i class="fas fa-briefcase"></i> ' + (alumni.experience || 'N/A') + '</span>' +
                        '<button class="btn btn-primary btn-sm" ' +
                            'id="req-btn-' + alumni.id + '" ' +
                            'onclick="sendMentorRequest(' + alumni.id + ', this)">' +
                            '<i class="fas fa-paper-plane"></i> Request' +
                        '</button>' +
                    '</div>';
                grid.appendChild(card);
            });
        })
        .catch(function () {
            var grid = document.getElementById('alumni-grid');
            if (grid) {
                grid.innerHTML = '<div style="text-align:center;color:#c53030;grid-column: 1 / -1;padding:40px 0;">Cannot connect to server. Make sure backend is running.</div>';
            }
        });
}

/* ==============================================
   SEARCH FILTER (called on input/sort change)
   ============================================== */
function searchAlumni() {
    var keyword = document.getElementById('search-input').value;
    loadAlumni(keyword);
}

/* ==============================================
   SEND MENTOR REQUEST — Calls POST /requests/send
   ============================================== */
function sendMentorRequest(alumniId, btn) {
    var studentId = localStorage.getItem('studentId');

    if (!studentId) {
        alert('Please login as a student first.');
        window.location.href = 'student-login.html';
        return;
    }

    btn.disabled = true;
    btn.textContent = '...';

    fetch(API_BASE + '/requests/send', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            studentId: parseInt(studentId),
            alumniId:  parseInt(alumniId)
        })
    })
    .then(function (res) {
        return res.json().then(function (data) {
            return { status: res.status, data: data };
        });
    })
    .then(function (result) {
        if (result.status === 201) {
            btn.textContent = '✓ Requested';
            btn.style.background = '#4B5563';
            showAlert('request-alert', 'success', 'Mentor request sent successfully!');
        } else {
            btn.disabled = false;
            btn.textContent = 'Request';
            showAlert('request-alert', 'error', result.data.message || 'Failed to send request.');
        }
    })
    .catch(function () {
        btn.disabled = false;
        btn.textContent = 'Request';
        showAlert('request-alert', 'error', 'Cannot connect to server.');
    });
}

/* ==============================================
   INIT
   ============================================== */
document.addEventListener('DOMContentLoaded', function () {
    loadAlumni();
});
