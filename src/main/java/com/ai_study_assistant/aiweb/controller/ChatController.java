package com.ai_study_assistant.aiweb.controller;

import java.util.List;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.ai_study_assistant.aiweb.model.Note;
import com.ai_study_assistant.aiweb.repository.NoteRepository;
import com.ai_study_assistant.aiweb.service.GeminiChatService;

@RestController
@RequestMapping("/api")
public class ChatController {

    @Autowired
    private GeminiChatService chatService;

    @Autowired
    private NoteRepository noteRepository;

    // ------------------------------
    // 🔵 AI CHAT ENDPOINT
    // ------------------------------
    @PostMapping("/chat")
    public Map<String, String> chat(@RequestBody Map<String, String> body) {
        String userMsg = body.get("message");
        String reply = chatService.askGemini(userMsg);

        // Respond as JSON
        return Map.of("reply", reply);
    }

    // ------------------------------
    // 🟢 CREATE NOTE
    // ------------------------------
    @PostMapping("/notes")
    public Map<String, String> saveNote(@RequestBody Map<String, String> body) {

        String title = body.get("title");
        String content = body.get("content");

        Note note = new Note();
        note.setTitle(title);
        note.setContent(content);

        noteRepository.save(note);

        return Map.of("status", "saved");
    }

    // ------------------------------
    // 🟡 GET ALL NOTES
    // ------------------------------
    @GetMapping("/notes")
    public List<Note> getNotes() {
        return noteRepository.findAll();
    }
}
