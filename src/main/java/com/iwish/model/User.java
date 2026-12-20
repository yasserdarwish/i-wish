/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

/**
 *
 * @author youss
 */
public class User {
     private final String username;   
     private final String email;
     private final String password;
     private final String userType;
     
     public User(String username, String email, String password, String userType){
     this.username=username;
     this.email=email;
     this.password=password;
     this.userType =userType;
     }
     
     public String getUserName(){
     return username;
     }
     public String getEmail(){
     return email;
     }
     public String getPassword(){
    return password;
    }
     public String getType(){
    return userType;
}
     
    
    
}
