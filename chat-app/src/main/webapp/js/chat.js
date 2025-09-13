// chat.js (compatible + defensive; keeps your exact WS URL)

(function () {
  // Wait until the DOM is ready so elements exist
  if (document.readyState === "loading") {
    document.addEventListener("DOMContentLoaded", init);
  } else {
    init();
  }

  function init() {
    var chatWindow = document.getElementById("chat-window");
    var input = document.getElementById("message");
    var sendBtn = document.getElementById("send");

    // Minimal guards (if the page doesn't have these, fail gracefully)
    if (!chatWindow) {
      console.error("chat.js: #chat-window not found");
      return;
    }
    if (!input) {
      console.error("chat.js: #message input not found");
      return;
    }
    if (!sendBtn) {
      console.error("chat.js: #send button not found");
      return;
    }

    // Disable send until socket opens
    sendBtn.disabled = true;

    function append(text, cssClass) {
      var msg = document.createElement("div");
      if (cssClass) msg.className = cssClass; // styling for notices
      msg.textContent = text;
      chatWindow.appendChild(msg);
      chatWindow.scrollTop = chatWindow.scrollHeight;
    }

    // ---- Keep THIS LINE exactly as you had it ----
    var socket = new WebSocket("ws://localhost:8080/chat-app/chat");
    // ----------------------------------------------

    socket.onopen = function () {
      append("Connected to chat.", "system");
      sendBtn.disabled = false;
      input.focus();
    };

    socket.onmessage = function (event) {
      append(event.data);
    };

    socket.onclose = function () {
      append("Disconnected from chat.", "system");
      sendBtn.disabled = true;
    };

    socket.onerror = function () {
      append("A connection error occurred.", "system");
    };

    function sendMessage() {
      var text = (input.value || "").trim();
      if (!text) return; // avoid sending blanks

      if (socket.readyState !== WebSocket.OPEN) {
        append("Not connected.", "system");
        return;
      }
      try {
        socket.send(text);
        input.value = "";
        input.focus();
      } catch (e) {
        append("Failed to send: " + e, "system");
      }
    }

    // UI 
    sendBtn.addEventListener("click", sendMessage);
    input.addEventListener("keydown", function (e) {
      if (e.key === "Enter") sendMessage();
    });

   
    window.sendMessage = sendMessage;
  }
})();
