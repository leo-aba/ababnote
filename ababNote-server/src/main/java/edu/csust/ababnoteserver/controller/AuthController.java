package edu.csust.ababnoteserver.controller;

import edu.csust.ababnoteserver.entity.ChangePasswordRequest;
import edu.csust.ababnoteserver.entity.LoginRequest;
import edu.csust.ababnoteserver.entity.LoginResponse;
import edu.csust.ababnoteserver.entity.RegisterRequest;
import edu.csust.ababnoteserver.entity.User;
import edu.csust.ababnoteserver.mapper.UserMapper;
import edu.csust.ababnoteserver.service.SessionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@Slf4j
@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    private final UserMapper userMapper;
    private final SessionService sessionService;

    @PostMapping("/login")
    @ResponseStatus(HttpStatus.OK)
    public LoginResponse login(@RequestBody LoginRequest request) {
        if (request == null || isBlank(request.getUserName()) || isBlank(request.getUserPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名和密码不能为空");
        }

        log.info("用户登录: {}", request.getUserName());
        User user = userMapper.findByUserName(request.getUserName());
        if (user == null || user.getUserPassword() == null || !user.getUserPassword().equals(request.getUserPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "用户名或密码错误");
        }

        String token = sessionService.createSession(user);
        return LoginResponse.builder()
                .token(token)
                .userId(user.getId())
                .userName(user.getUserName())
                .build();
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.OK)
    public String register(@RequestBody RegisterRequest request) {
        if (request == null || isBlank(request.getUserName()) || isBlank(request.getUserPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名和密码不能为空");
        }
        if (request.getUserName().length() < 3) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "用户名长度不能少于3位");
        }
        if (request.getUserPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "密码长度不能少于6位");
        }

        User existingUser = userMapper.findByUserName(request.getUserName());
        if (existingUser != null) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "用户名已存在");
        }

        userMapper.insert(request.getUserName(), request.getUserPassword());
        log.info("用户注册: {}", request.getUserName());
        return "注册成功，请登录";
    }

    @PostMapping("/change-password")
    @ResponseStatus(HttpStatus.OK)
    public String changePassword(@RequestHeader(value = "Authorization", required = false) String authorizationHeader,
                                 @RequestBody ChangePasswordRequest request) {
        int userId = sessionService.requireUserId(extractToken(authorizationHeader));
        if (request == null || isBlank(request.getOldPassword()) || isBlank(request.getNewPassword())) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "旧密码和新密码不能为空");
        }
        if (request.getNewPassword().length() < 6) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "新密码长度不能少于6位");
        }

        User user = userMapper.findById(userId);
        if (user == null || user.getUserPassword() == null || !user.getUserPassword().equals(request.getOldPassword())) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "旧密码不正确");
        }

        userMapper.updatePasswordById(userId, request.getNewPassword());
        sessionService.invalidateUserSessions(userId);
        log.info("用户修改密码: {}", user.getUserName());
        return "密码修改成功，请重新登录";
    }

    private boolean isBlank(String value) {
        return value == null || value.isBlank();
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
