/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.network;

/**
 *
 * @author Yasser
 */
public enum RequestType {
    // Authentication
    LOGIN,
    REGISTER,
    LOGOUT,
    // Friends
    SEARCH_USER,
    SEND_FRIEND_REQUEST,
    ACCEPT_FRIEND_REQUEST,
    REJECT_FRIEND_REQUEST,
    REMOVE_FRIEND,
    GET_FRIENDS,
    // Groups
    CREATE_GROUP,
    JOIN_GROUP,
    LEAVE_GROUP,
    GET_GROUPS,
    SEND_GROUP_MESSAGE,
    // Private chat
    SEND_PRIVATE_MESSAGE,
    GET_PRIVATE_MESSAGES,
    // Notifications
    GET_NOTIFICATIONS,
    MARK_NOTIFICATION_READ,
    // Wish lists
    CREATE_WISHLIST,
    ADD_WISHLIST_ITEM,
    REMOVE_WISHLIST_ITEM,
    GET_WISHLIST,
    // Contributions
    CONTRIBUTE_TO_ITEM,
    GET_CONTRIBUTIONS
}
