package com.ai_study_assistant.aiweb.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.ai_study_assistant.aiweb.model.Note;

public interface NoteRepository extends JpaRepository<Note, Long> {}

