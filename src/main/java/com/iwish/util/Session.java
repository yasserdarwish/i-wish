/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.util;

import com.iwish.model.User;

/**
 *
 * @author Yasser
 */
public class Session {
    private static User currentUser;

    public static void setCurrentUser(User user) {
        currentUser = user;
    }

    public static User getCurrentUser() {
        return currentUser;
    }

    public static String getUsername() {
        if (currentUser == null) {
            return null;
        }

        return currentUser.getUserName();
    }

    public static void clear() {
        currentUser = null;
    }
}
