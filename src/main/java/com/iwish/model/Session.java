/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.model;

/**
 *
 * @author youss
 */
public class Session {
    
     private static User currentUser;
    
    public static void setCurrentUser(User user){
    currentUser =user;
        
    }
    public static User getCurrentUser(){
    return currentUser;
    }
    
    public static String getUserName(){
    return currentUser != null ? currentUser.getUserName(): null;
    }
    public static void clear(){
    currentUser= null;
    }
    
}
