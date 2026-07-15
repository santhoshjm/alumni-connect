// feed.js
// Alumni Feed interactive script

// API_BASE is resolved globally from common.js

var userType = localStorage.getItem('userType');
var currentUserId = userType === 'student' ? localStorage.getItem('studentId') : localStorage.getItem('alumniId');
var currentUserName = userType === 'student' ? localStorage.getItem('studentName') : localStorage.getItem('alumniName');

document.addEventListener('DOMContentLoaded', function () {
    if (!currentUserId || !userType) {
        alert('Please login to view the alumni feed.');
        window.location.href = 'index.html';
        return;
    }

    // Show post creator form only for Alumni
    if (userType === 'alumni') {
        var widget = document.getElementById('post-creator-widget');
        if (widget) widget.style.display = 'block';
    }

    loadPosts();
});

function loadPosts() {
    fetch(API_BASE + '/posts')
        .then(res => res.json())
        .then(posts => {
            var container = document.getElementById('posts-list');
            if (!container) return;

            if (posts.length === 0) {
                container.innerHTML = '<p style="text-align: center; color: #718096; padding: 40px 0;">No insights have been posted yet. Check back later!</p>';
                return;
            }

            container.innerHTML = '';
            posts.forEach(post => {
                var card = document.createElement('div');
                card.className = 'post-card';
                card.id = 'post-' + post.id;

                var postTypeLabel = post.postType.replace('_', ' ');
                var imgHtml = post.imageUrl ? '<img src="' + post.imageUrl + '" class="post-image" alt="Post attachment">' : '';

                card.innerHTML = 
                    '<div class="post-header">' +
                        '<div class="post-author-avatar"><i class="fas fa-user-graduate"></i></div>' +
                        '<div class="post-author-info" style="flex: 1;">' +
                            '<h4>' + post.alumni.name + '</h4>' +
                            '<p>' + post.alumni.designation + ' at ' + post.alumni.company + ' | Dept: ' + post.alumni.department + '</p>' +
                        '</div>' +
                        '<span class="post-badge">' + postTypeLabel + '</span>' +
                    '</div>' +
                    '<div class="post-content">' + post.content + '</div>' +
                    imgHtml +
                    '<div class="post-actions">' +
                        '<button class="post-action-btn" onclick="likePost(' + post.id + ', this)">' +
                            '<i class="fas fa-thumbs-up"></i> Like (<span class="like-count">' + post.likesCount + '</span>)' +
                        '</button>' +
                        '<span style="color: #718096; font-size: 0.85rem; display: flex; align-items: center; gap: 6px;">' +
                            '<i class="fas fa-comments"></i> Comments (' + post.commentsCount + ')' +
                        '</span>' +
                    '</div>' +
                    '<div class="comments-section">' +
                        '<div class="comments-list" id="comments-list-' + post.id + '" style="margin-bottom: 10px;">' +
                            '<p style="font-size:0.75rem; color:#888;">Loading comments...</p>' +
                        '</div>' +
                        '<form class="comment-input-form" onsubmit="return submitComment(event, ' + post.id + ');">' +
                            '<input type="text" placeholder="Write a comment..." id="comment-input-' + post.id + '" required>' +
                            '<button type="submit" class="btn btn-secondary btn-sm" style="padding: 6px 12px; font-size: 0.8rem;">Comment</button>' +
                        '</form>' +
                    '</div>';

                container.appendChild(card);
                loadComments(post.id);
            });
        })
        .catch(err => {
            console.error('Failed to load feed posts:', err);
            var container = document.getElementById('posts-list');
            if (container) {
                container.innerHTML = '<p style="text-align: center; color: #c53030; padding: 40px 0;">Failed to load feed from server.</p>';
            }
        });
}

function loadComments(postId) {
    fetch(API_BASE + '/posts/' + postId + '/comments')
        .then(res => res.json())
        .then(comments => {
            var listDiv = document.getElementById('comments-list-' + postId);
            if (!listDiv) return;

            if (comments.length === 0) {
                listDiv.innerHTML = '<p style="font-size:0.75rem; color:#a0aec0; margin: 0;">No comments yet. Be the first to reply!</p>';
                return;
            }

            listDiv.innerHTML = '';
            comments.forEach(c => {
                var div = document.createElement('div');
                div.className = 'comment-item';
                div.innerHTML = '<strong>' + c.commenterName + ' (' + c.commenterRole + '):</strong> ' + c.content;
                listDiv.appendChild(div);
            });
        })
        .catch(err => console.error('Failed to load comments for post ' + postId, err));
}

function likePost(postId, btn) {
    fetch(API_BASE + '/posts/' + postId + '/like?userId=' + currentUserId + '&userRole=' + userType.toUpperCase(), {
        method: 'POST'
    })
    .then(res => res.json())
    .then(post => {
        var countSpan = btn.querySelector('.like-count');
        if (countSpan) countSpan.textContent = post.likesCount;
        btn.classList.toggle('liked');
    })
    .catch(err => console.error('Error toggling like:', err));
}

function submitComment(e, postId) {
    e.preventDefault();
    var input = document.getElementById('comment-input-' + postId);
    if (!input || input.value.trim() === '') return false;

    var text = input.value.trim();

    fetch(API_BASE + '/posts/' + postId + '/comments?commenterId=' + currentUserId +
               '&commenterName=' + encodeURIComponent(currentUserName) +
               '&commenterRole=' + userType.toUpperCase(), {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ content: text })
    })
    .then(res => {
        if (res.ok) {
            input.value = '';
            loadComments(postId);
            // Refresh post comments count in UI
            fetch(API_BASE + '/posts')
                .then(r => r.json())
                .then(posts => {
                    var post = posts.find(p => p.id === postId);
                    if (post) {
                        // find card comment element text
                        var card = document.getElementById('post-' + postId);
                        if (card) {
                            var commentsSpan = card.querySelector('.fa-comments').parentNode;
                            if (commentsSpan) commentsSpan.innerHTML = '<i class="fas fa-comments"></i> Comments (' + post.commentsCount + ')';
                        }
                    }
                });
        }
    })
    .catch(err => console.error('Error sending comment:', err));

    return false;
}

function handleCreatePost(e) {
    e.preventDefault();
    var content = document.getElementById('post-content').value;
    var type = document.getElementById('post-type').value;
    var imageUrl = document.getElementById('post-image-url').value;

    if (!content) return false;

    fetch(API_BASE + '/posts?alumniId=' + currentUserId, {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({
            content: content,
            postType: type,
            imageUrl: imageUrl
        })
    })
    .then(res => {
        if (res.ok) {
            showAlert('posts-alert', 'success', 'Insight published to the feed timeline!');
            document.getElementById('create-post-form').reset();
            loadPosts();
        } else {
            showAlert('posts-alert', 'error', 'Failed to publish insight.');
        }
    })
    .catch(err => {
        showAlert('posts-alert', 'error', 'Server error: ' + err.message);
    });

    return false;
}
