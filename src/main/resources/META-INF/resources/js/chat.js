"use strict";

const messagesDiv = document.getElementById("messages");
const chatForm = document.getElementById("chat-form");
const messageInput = document.getElementById("message-input");
const sendBtn = document.getElementById("send-btn");
const statusBar = document.getElementById("status-bar");

let ws = null;
let streaming = false;
let currentAssistantBubble = null;
let userScrolledUp = false;
let reconnectDelay = 1000;
const MAX_RECONNECT_DELAY = 30000;

function connectWebSocket() {
    const protocol = location.protocol === "https:" ? "wss:" : "ws:";
    ws = new WebSocket(protocol + "//" + location.host + "/chat");

    ws.onopen = function () {
        reconnectDelay = 1000;
        hideStatus();
        sendBtn.disabled = messageInput.value.trim().length === 0;
    };

    ws.onmessage = function (event) {
        const frame = JSON.parse(event.data);

        if (frame.type === "token") {
            if (!currentAssistantBubble) {
                currentAssistantBubble = addMessage("", "assistant");
            }
            currentAssistantBubble.textContent += frame.content;
            autoScroll();
        } else if (frame.type === "done") {
            currentAssistantBubble = null;
            streaming = false;
            enableInput();
        } else if (frame.type === "error") {
            addMessage(frame.content, "error");
            currentAssistantBubble = null;
            streaming = false;
            enableInput();
        }
    };

    ws.onclose = function () {
        showStatus("Connection lost. Reconnecting in " + Math.round(reconnectDelay / 1000) + "s...");
        disableInput();
        setTimeout(connectWebSocket, reconnectDelay);
        reconnectDelay = Math.min(reconnectDelay * 2, MAX_RECONNECT_DELAY);
    };

    ws.onerror = function () {
        // onclose will fire after onerror
    };
}

function addMessage(text, role) {
    const div = document.createElement("div");
    div.className = "message " + role;
    div.textContent = text;
    messagesDiv.appendChild(div);
    autoScroll();
    return div;
}

function autoScroll() {
    if (!userScrolledUp) {
        messagesDiv.scrollTop = messagesDiv.scrollHeight;
    }
}

function disableInput() {
    messageInput.disabled = true;
    sendBtn.disabled = true;
}

function enableInput() {
    messageInput.disabled = false;
    sendBtn.disabled = messageInput.value.trim().length === 0;
    messageInput.focus();
}

function showStatus(msg) {
    statusBar.textContent = msg;
    statusBar.classList.remove("hidden");
}

function hideStatus() {
    statusBar.classList.add("hidden");
}

// Track user scroll position
messagesDiv.addEventListener("scroll", function () {
    const atBottom =
        messagesDiv.scrollHeight - messagesDiv.scrollTop - messagesDiv.clientHeight < 40;
    userScrolledUp = !atBottom;
});

// Enable/disable send button based on input content
messageInput.addEventListener("input", function () {
    if (!streaming && ws && ws.readyState === WebSocket.OPEN) {
        sendBtn.disabled = messageInput.value.trim().length === 0;
    }
});

// Send message on form submit
chatForm.addEventListener("submit", function (e) {
    e.preventDefault();
    const content = messageInput.value.trim();
    if (!content || streaming || !ws || ws.readyState !== WebSocket.OPEN) return;

    addMessage(content, "user");
    ws.send(JSON.stringify({ type: "user_message", content: content }));
    messageInput.value = "";
    streaming = true;
    disableInput();
});

// Connect on page load
connectWebSocket();
