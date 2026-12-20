/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.time.LocalDate;

/**
 *
 * @author Abo Alkhair
 */
public class User {
    private int userId;
    private String name;
    private String password;
    private LocalDate birthDate;
    
    public static final int STATUS_OFFLINE = 0;
    public static final int STATUS_ONLINE = 1;
    private int status;

    public User() {}

    public User(int userId, String name, String password, LocalDate birthDate , int status) {
        this.userId = userId;
        this.name = name;
        this.password = password;
        this.birthDate = birthDate;
        this.status = status;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public LocalDate getBirthDate() {
        return birthDate;
    }

    public void setBirthDate(LocalDate birthDate) {
        this.birthDate = birthDate;
    }
    
    public void setStatus(int status){
    
        this.status = status;
        
    }
    
    public int getStatus(){
    
        return this.status;
    }
    
    public boolean isOnline(){
     
        return status == STATUS_ONLINE;
    }
    
}
