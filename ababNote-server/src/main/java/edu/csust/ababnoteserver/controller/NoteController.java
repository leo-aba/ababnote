package edu.csust.ababnoteserver.controller;

import edu.csust.ababnoteserver.entity.Note;
import edu.csust.ababnoteserver.service.NoteService;
import edu.csust.ababnoteserver.service.SessionService;
import edu.csust.ababnoteserver.websocket.NoteWebSocketHandler;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/note")
@CrossOrigin(origins = "*")
public class NoteController {

    private final NoteService noteService;
    private final SessionService sessionService;
    private final NoteWebSocketHandler noteWebSocketHandler;

    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    public String get(@RequestHeader(value = "Authorization", required = false) String authorizationHeader) {
        int userId = sessionService.requireUserId(extractToken(authorizationHeader));
        log.info("读取笔记, userId={}", userId);
        return noteService.getContentByUserId(userId);
    }

    @PutMapping
    @ResponseStatus(HttpStatus.OK)
    public Integer put(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                       @RequestBody Note note) {
        int userId = sessionService.requireUserId(extractToken(authorizationHeader));
        if (note == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "笔记内容不能为空");
        }

        log.info("修改笔记, userId={}", userId);
        String safeContent = note.getNote() == null ? "" : note.getNote();
        noteService.saveContent(userId, safeContent);
        noteWebSocketHandler.sendToUser(userId, safeContent);
        return 233;
    }

    private String extractToken(String authorizationHeader) {
        if (authorizationHeader == null || authorizationHeader.isBlank()) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "未登录");
        }

        String prefix = "Bearer ";
        if (!authorizationHeader.startsWith(prefix)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "登录凭证格式错误");
        }
        return authorizationHeader.substring(prefix.length()).trim();
    }
}
