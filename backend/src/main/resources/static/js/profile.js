/*
    profile.js
    Alumni Connect Portal
    Loads student or alumni profile info from the backend and fills the form fields.
    Updates student or alumni profiles using fetch() PUT API.
*/

// API_BASE is resolved globally from common.js

function loadProfile() {
    var userType = localStorage.getItem('userType');
    
    if (userType === 'student') {
        var studentId = localStorage.getItem('studentId');
        if (!studentId) {
            alert('Please login as a student to access profile.');
            window.location.href = 'student-login.html';
            return;
        }
        
        // Show student fields, hide alumni fields
        var studentDiv = document.getElementById('student-fields');
        var alumniDiv = document.getElementById('alumni-fields');
        if (studentDiv) studentDiv.style.display = 'block';
        if (alumniDiv) alumniDiv.style.display = 'none';

        fetch(API_BASE + '/students/' + studentId)
            .then(function (res) { return res.json(); })
            .then(function (student) {
                document.getElementById('profile-name').value = student.name || '';
                document.getElementById('profile-email').value = student.email || '';
                document.getElementById('profile-phone').value = student.phone || '';
                document.getElementById('profile-department').value = student.department || '';
                document.getElementById('profile-year').value = student.year || '1';
                document.getElementById('profile-skills').value = student.skills || '';
                document.getElementById('profile-about').value = student.about || '';
            })
            .catch(function () {
                console.log('Error loading student profile details.');
            });

    } else if (userType === 'alumni') {
        var alumniId = localStorage.getItem('alumniId');
        if (!alumniId) {
            alert('Please login as an alumni to access profile.');
            window.location.href = 'alumni-login.html';
            return;
        }

        // Show alumni fields, hide student fields
        var studentDiv = document.getElementById('student-fields');
        var alumniDiv = document.getElementById('alumni-fields');
        if (studentDiv) studentDiv.style.display = 'none';
        if (alumniDiv) alumniDiv.style.display = 'block';

        fetch(API_BASE + '/alumni/' + alumniId)
            .then(function (res) { return res.json(); })
            .then(function (alumni) {
                document.getElementById('profile-name').value = alumni.name || '';
                document.getElementById('profile-email').value = alumni.email || '';
                document.getElementById('profile-phone').value = alumni.phone || '';
                document.getElementById('profile-department').value = alumni.department || '';
                document.getElementById('profile-company').value = alumni.company || '';
                document.getElementById('profile-designation').value = alumni.designation || '';
                document.getElementById('profile-experience').value = alumni.experience || '';
                document.getElementById('profile-grad-year').value = alumni.batch || '';
                document.getElementById('profile-skills').value = alumni.skills || '';
                document.getElementById('profile-about').value = alumni.about || '';
            })
            .catch(function () {
                console.log('Error loading alumni profile details.');
            });
    } else {
        alert('Session expired. Please login again.');
        window.location.href = 'index.html';
    }
}

function validateProfile() {
    var name = document.getElementById('profile-name').value;
    var email = document.getElementById('profile-email').value;
    var isValid = true;

    clearAllErrors('profile-form');

    if (isEmpty(name))  { showError('profile-name', 'Name is required.'); isValid = false; }
    if (isEmpty(email)) { showError('profile-email', 'Email is required.'); isValid = false; }
    else if (!isValidEmail(email)) { showError('profile-email', 'Enter a valid email.'); isValid = false; }

    var userType = localStorage.getItem('userType');
    
    if (userType === 'alumni') {
        var company = document.getElementById('profile-company').value;
        var designation = document.getElementById('profile-designation').value;
        var experience = document.getElementById('profile-experience').value;
        var gradYear = document.getElementById('profile-grad-year').value;

        if (isEmpty(company)) { showError('profile-company', 'Company is required.'); isValid = false; }
        if (isEmpty(designation)) { showError('profile-designation', 'Designation is required.'); isValid = false; }
        if (isEmpty(experience)) { showError('profile-experience', 'Experience is required.'); isValid = false; }
        if (isEmpty(gradYear)) { showError('profile-grad-year', 'Graduation year is required.'); isValid = false; }
    }

    if (!isValid) return false;

    var submitBtn = document.querySelector('#profile-form button[type="submit"]');
    setLoading(submitBtn, true);

    if (userType === 'student') {
        var studentId = localStorage.getItem('studentId');
        fetch(API_BASE + '/students/' + studentId, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                name: name,
                email: email,
                phone: document.getElementById('profile-phone').value,
                department: document.getElementById('profile-department').value,
                year: document.getElementById('profile-year').value,
                skills: document.getElementById('profile-skills').value,
                about: document.getElementById('profile-about').value,
                password: ''
            })
        })
        .then(function (res) {
            setLoading(submitBtn, false);
            if (res.ok) {
                showAlert('profile-alert', 'success', 'Profile updated successfully.');
                return res.json().then(function (data) {
                    localStorage.setItem('studentName', data.name);
                    localStorage.setItem('studentDept', data.department || '');
                    localStorage.setItem('studentYear', data.year || '');
                });
            } else {
                showAlert('profile-alert', 'error', 'Failed to update profile.');
            }
        })
        .catch(function () {
            setLoading(submitBtn, false);
            showAlert('profile-alert', 'error', 'Cannot connect to server.');
        });
    } else if (userType === 'alumni') {
        var alumniId = localStorage.getItem('alumniId');
        fetch(API_BASE + '/alumni/' + alumniId, {
            method: 'PUT',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({
                name: name,
                email: email,
                phone: document.getElementById('profile-phone').value,
                department: document.getElementById('profile-department').value,
                company: document.getElementById('profile-company').value,
                designation: document.getElementById('profile-designation').value,
                experience: document.getElementById('profile-experience').value,
                batch: document.getElementById('profile-grad-year').value,
                skills: document.getElementById('profile-skills').value,
                about: document.getElementById('profile-about').value,
                password: ''
            })
        })
        .then(function (res) {
            setLoading(submitBtn, false);
            if (res.ok) {
                showAlert('profile-alert', 'success', 'Profile updated successfully.');
                return res.json().then(function (data) {
                    localStorage.setItem('alumniName', data.name);
                    localStorage.setItem('alumniCompany', data.company || '');
                    localStorage.setItem('alumniDept', data.department || '');
                });
            } else {
                showAlert('profile-alert', 'error', 'Failed to update profile.');
            }
        })
        .catch(function () {
            setLoading(submitBtn, false);
            showAlert('profile-alert', 'error', 'Cannot connect to server.');
        });
    }

    return false;
}

document.addEventListener('DOMContentLoaded', function () {
    loadProfile();
});
