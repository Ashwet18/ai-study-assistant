function showSection(sectionId) {
  document.querySelectorAll("section").forEach(s => s.classList.remove("active"));
  document.getElementById(sectionId).classList.add("active");
}

// ---------------------- SEND MESSAGE ------------------------
function sendMessage() {
  const input = document.getElementById("userInput").value.trim();
  if (!input) return;

  const chatBox = document.getElementById("chatBox");

  // User bubble
  const userDiv = document.createElement("div");
  userDiv.classList.add("chat-msg", "user-msg");
  userDiv.innerHTML = `<p>👤 You: ${input}</p>`;
  chatBox.appendChild(userDiv);

  fetch("/api/chat", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ message: input })
  })
  .then(res => res.json())
  .then(data => displayAIResponse(data.reply))
  .catch(() => {
    const errorDiv = document.createElement("div");
    errorDiv.classList.add("chat-msg", "ai-msg");
    errorDiv.innerHTML = `<p>⚠️ AI is not responding.</p>`;
    chatBox.appendChild(errorDiv);
  });

  document.getElementById("userInput").value = "";
}

// ---------------------- DISPLAY AI RESPONSE ------------------------
function displayAIResponse(text) {
  const chatBox = document.getElementById("chatBox");

  const aiDiv = document.createElement("div");
  aiDiv.classList.add("chat-msg", "ai-msg");

  const lines = text.split("\n");
  let pre = null;

  lines.forEach(line => {
    if (line.startsWith("```")) {
      if (pre === null) {
        pre = document.createElement("pre");
        aiDiv.appendChild(pre);
      } else {
        pre = null;
      }
      return;
    }

    if (pre) {
      pre.textContent += line + "\n";
    } else {
      const p = document.createElement("p");
      p.textContent = line;
      aiDiv.appendChild(p);
    }
  });

  chatBox.appendChild(aiDiv);
  chatBox.scrollTop = chatBox.scrollHeight;
}

// ---------------------- NOTES ------------------------
function saveNote() {
  const title = document.getElementById("noteTitle").value.trim();
  const content = document.getElementById("noteContent").value.trim();
  if (!title || !content) return alert("Please fill out all fields");

  fetch("/api/notes", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ title, content })
  }).then(() => loadNotes());

  document.getElementById("noteTitle").value = "";
  document.getElementById("noteContent").value = "";
}

function loadNotes() {
  fetch("/api/notes")
    .then(res => res.json())
    .then(notes => {
      const list = document.getElementById("notesList");
      list.innerHTML = "";

      notes.forEach(n => {
        const div = document.createElement("div");
        div.className = "note-item";
        div.innerHTML = `<strong>${n.title}</strong><p>${n.content}</p>`;
        list.appendChild(div);
      });
    });
}

window.onload = loadNotes;
