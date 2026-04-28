package edu.csust.ababnoteserver.service;

import edu.csust.ababnoteserver.entity.Note;
import edu.csust.ababnoteserver.mapper.NoteMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NoteService {

    private final NoteMapper noteMapper;

    public String getContentByUserId(Integer userId) {
        Note note = noteMapper.getLatestByUserId(userId);
        return note == null || note.getNote() == null ? "" : note.getNote();
    }

    public void saveContent(Integer userId, String content) {
        Note note = noteMapper.getLatestByUserId(userId);
        String safeContent = content == null ? "" : content;
        if (note == null) {
            noteMapper.insert(userId, safeContent);
            return;
        }
        noteMapper.updateById(note.getId(), safeContent);
    }
}
