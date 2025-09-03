package com.jpcenz.mongoredislogin.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.mongodb.core.mapping.Document;

@Document(collection = "login_management")
public class LoginManagement {
    @Id
    public String id;
    public String userid;
    public String username;

}
