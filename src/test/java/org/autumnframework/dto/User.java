package org.autumnframework.dto;

import javax.swing.text.html.parser.TagElement;

public class User {
    private String username;

    private String age;

    private String sex;

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setAge(String age) {
        this.age = age;
    }

    public String getAge() {
        return age;
    }

    public User(){}

    public User(String username, String age, String sex){
        this.username = username;
        this.age = age;
        this.sex = sex;
    }
}
