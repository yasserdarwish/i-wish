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

    public static String getInitials() {
        if (currentUser == null || currentUser.getUserName() == null) {
            return "?";
        }

        String[] parts = currentUser.getUserName().trim().split("\\s+");
        StringBuilder initials = new StringBuilder();
        initials.append(Character.toUpperCase(parts[0].charAt(0)));

        if (parts.length > 1) {
            initials.append(Character.toUpperCase(parts[1].charAt(0)));
        }

        return initials.toString();
    }
}
