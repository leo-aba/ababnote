package edu.csust.ababnoteserver.entity;

import lombok.Data;

@Data
public class LoginRequest {
    private String userName;
    private String userPassword;
}
