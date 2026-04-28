package edu.csust.ababnoteserver.entity;

import lombok.Data;

@Data
public class RegisterRequest {
    private String userName;
    private String userPassword;
}
