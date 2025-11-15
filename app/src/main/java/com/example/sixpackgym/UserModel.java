package com.example.sixpackgym;

public class UserModel {

    public String phone;
    public String password;
    public long createdAt;

    public UserModel() {}

    public UserModel(String phone, String password, long createdAt) {
        this.phone = phone;
        this.password = password;
        this.createdAt = createdAt;
    }
}
