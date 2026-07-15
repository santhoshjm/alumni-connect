// chat.js
// Handles WebSocket-based real-time 1-to-1 chat

// API_BASE is resolved globally from common.js

var socket = null;
var currentUserType = localStorage.getItem('userType');
var currentUserId = currentUserType === 'student' ? localStorage.getItem('studentId') : localStorage.getItem('alumniId');
var currentUserName = currentUserType === 'student' ? localStorage.getItem('studentName') : localStorage.getItem('alumniName');

var activeChatRoomId = null;
var activeRecipientId = null;
var activeRecipientName = "";

function connectWebSocket() {
    var placeholder = document.getElementById('chat-placeholder');
    var input = document.getElementById('chat-message-input');
    var btn = document.getElementById('chat-send-btn');

    if (!currentUserId) {
        if (placeholder) {
            placeholder.innerHTML = '<i class="fas fa-exclamation-triangle" style="font-size:2rem;color:#c53030;margin-bottom:10px;display:block;"></i>Please login first to chat.';
        }
        return;
    }

    var wsProto = window.location.protocol === 'https:' ? 'wss://' : 'ws://';
    var wsHost = window.location.host || 'localhost:8081';
    var wsUrl = wsProto + wsHost + '/ws-chat?userId=' + currentUserId;

    try {
        socket = new WebSocket(wsUrl);

        socket.onopen = function () {
            console.log('Connected to WebSocket server.');
            if (placeholder) placeholder.style.display = 'none';
            
            appendSystemMessage('Connected to live chat server.');
            loadChatRooms();
        };

        socket.onmessage = function (event) {
            try {
                var message = JSON.parse(event.data);
                // Append message only if it belongs to the active chat room
                if (message.chatRoomId === activeChatRoomId) {
                    appendMessage(message.senderName, message.content, message.senderId.toString() === currentUserId.toString() ? 'outgoing' : 'incoming');
                    // Mark as seen
                    markChatRoomSeen(activeChatRoomId);
                } else {
                    console.log("Received background message from room: " + message.chatRoomId);
                }
            } catch (e) {
                console.warn('Could not parse WS message:', e);
            }
        };

        socket.onclose = function () {
            console.log('WebSocket connection closed.');
            if (placeholder) {
                placeholder.style.display = 'block';
                placeholder.innerHTML = '<i class="fas fa-plug" style="font-size:2rem;color:#666;margin-bottom:10px;display:block;"></i>Connection lost. Try refreshing the page to reconnect.';
            }
            if (input) input.disabled = true;
            if (btn) btn.disabled = true;
        };

        socket.onerror = function () {
            console.log('WebSocket error occurred.');
        };

    } catch (e) {
        console.error('WebSocket connection failed:', e);
    }
}

function loadChatRooms() {
    fetch(API_BASE + '/chat/rooms?userId=' + currentUserId + '&role=' + currentUserType)
        .then(res => res.json())
        .then(rooms => {
            var select = document.getElementById('chatroom-select');
            if (!select) return;

            if (rooms.length === 0) {
                select.innerHTML = '<option value="">-- No Active Chats (Send follow requests first) --</option>';
                return;
            }

            select.innerHTML = '<option value="">-- Select a conversation --</option>';
            rooms.forEach(room => {
                var recipientName = currentUserType === 'student' ? room.alumni.name : room.student.name;
                var opt = document.createElement('option');
                opt.value = room.id;
                opt.textContent = "Chat with " + recipientName + " (" + (currentUserType === 'student' ? 'Alumni' : 'Student') + ")";
                // Store recipient details as attributes
                var recId = currentUserType === 'student' ? room.alumni.id : room.student.id;
                opt.setAttribute('data-recipient-id', recId);
                opt.setAttribute('data-recipient-name', recipientName);
                select.appendChild(opt);
            });
        })
        .catch(err => {
            console.error('Error loading chatrooms:', err);
        });
}

function selectChatRoom(roomId) {
    activeChatRoomId = roomId;
    
    var input = document.getElementById('chat-message-input');
    var btn = document.getElementById('chat-send-btn');
    var messagesContainer = document.getElementById('chat-messages');

    if (!roomId) {
        if (input) input.disabled = true;
        if (btn) btn.disabled = true;
        if (messagesContainer) {
            messagesContainer.innerHTML = '<div style="text-align: center; color: #888; margin-top: 150px;">Select a conversation to start chatting.</div>';
        }
        activeRecipientId = null;
        activeRecipientName = "";
        return;
    }

    if (input) input.disabled = false;
    if (btn) btn.disabled = false;

    // Resolve recipient info
    var select = document.getElementById('chatroom-select');
    var selectedOpt = select.options[select.selectedIndex];
    activeRecipientId = selectedOpt.getAttribute('data-recipient-id');
    activeRecipientName = selectedOpt.getAttribute('data-recipient-name');

    // Load Message History
    if (messagesContainer) {
        messagesContainer.innerHTML = '<div style="text-align: center; color: #888; margin-top: 150px;">Loading chat history...</div>';
    }

    fetch(API_BASE + '/chat/rooms/' + roomId + '/messages')
        .then(res => res.json())
        .then(messages => {
            if (messagesContainer) messagesContainer.innerHTML = '';
            messages.forEach(msg => {
                var type = msg.senderId.toString() === currentUserId.toString() ? 'outgoing' : 'incoming';
                var name = msg.senderId.toString() === currentUserId.toString() ? 'You' : activeRecipientName;
                appendMessage(name, msg.content, type);
            });
            markChatRoomSeen(roomId);
        })
        .catch(err => {
            console.error('Failed to load chat history:', err);
            if (messagesContainer) {
                messagesContainer.innerHTML = '<div style="text-align: center; color: #c53030; margin-top: 150px;">Failed to load chat history.</div>';
            }
        });
}

function markChatRoomSeen(roomId) {
    fetch(API_BASE + '/chat/rooms/' + roomId + '/seen?recipientId=' + currentUserId, {
        method: 'POST'
    }).catch(err => console.warn('Could not mark seen:', err));
}

function appendMessage(sender, text, type) {
    var messagesContainer = document.getElementById('chat-messages');
    if (!messagesContainer) return;

    var wrapper = document.createElement('div');
    wrapper.style.display = 'flex';
    wrapper.style.flexDirection = 'column';
    wrapper.style.maxWidth = '70%';

    if (type === 'outgoing') {
        wrapper.style.alignSelf = 'flex-end';
        wrapper.style.alignItems = 'flex-end';
    } else if (type === 'incoming') {
        wrapper.style.alignSelf = 'flex-start';
        wrapper.style.alignItems = 'flex-start';
    }

    var bubble = document.createElement('div');
    bubble.style.padding = '8px 14px';
    bubble.style.borderRadius = '6px';
    bubble.style.fontSize = '0.9rem';

    if (type === 'outgoing') {
        bubble.style.backgroundColor = '#2F855A';
        bubble.style.color = '#ffffff';
    } else if (type === 'incoming') {
        bubble.style.backgroundColor = '#E5E7EB';
        bubble.style.color = '#111827';
    }

    bubble.textContent = text;

    var label = document.createElement('span');
    label.style.fontSize = '0.75rem';
    label.style.color = '#888';
    label.style.marginTop = '2px';
    label.textContent = sender;

    wrapper.appendChild(bubble);
    wrapper.appendChild(label);
    messagesContainer.appendChild(wrapper);

    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

function appendSystemMessage(text) {
    var messagesContainer = document.getElementById('chat-messages');
    if (!messagesContainer) return;

    var bubble = document.createElement('div');
    bubble.style.alignSelf = 'center';
    bubble.style.padding = '6px 12px';
    bubble.style.backgroundColor = '#FEF3C7';
    bubble.style.color = '#92400E';
    bubble.style.borderRadius = '6px';
    bubble.style.fontStyle = 'italic';
    bubble.style.fontSize = '0.8rem';
    bubble.textContent = text;

    messagesContainer.appendChild(bubble);
    messagesContainer.scrollTop = messagesContainer.scrollHeight;
}

function handleSend(event) {
    event.preventDefault();
    var input = document.getElementById('chat-message-input');
    if (!input || !activeChatRoomId) return false;

    var text = input.value.trim();
    if (text === '') return false;

    if (socket && socket.readyState === WebSocket.OPEN) {
        var payload = {
            chatRoomId: activeChatRoomId,
            senderId: currentUserId,
            senderRole: currentUserType.toUpperCase(),
            senderName: currentUserName || 'User',
            recipientId: activeRecipientId,
            content: text
        };
        socket.send(JSON.stringify(payload));
        appendMessage('You', text, 'outgoing');
    } else {
        alert('Chat server is offline. Try reloading.');
    }

    input.value = '';
    return false;
}

document.addEventListener('DOMContentLoaded', function () {
    connectWebSocket();
});
