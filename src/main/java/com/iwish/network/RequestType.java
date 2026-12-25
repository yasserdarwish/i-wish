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
    GET_FRIEND_REQUESTS,

    // Groups
    CREATE_GROUP,
    JOIN_GROUP,
    LEAVE_GROUP,
    GET_GROUPS,

    // Private chat
    SEND_PRIVATE_MESSAGE,
    GET_PRIVATE_MESSAGES,

    // Notifications
    GET_NOTIFICATIONS,
    MARK_NOTIFICATION_READ,

    // Wish lists
    ADD_WISHLIST_ITEM,
    REMOVE_WISHLIST_ITEM,
    GET_WISHLIST,
    GET_WISHLIST_ITEMS_IDS,

    // Contributions
    CONTRIBUTE_TO_ITEM,
    GET_CONTRIBUTIONS,
    
    // Catalog Items
    GET_ALL_ITEMS,
    ADD_ITEM,
    UPDATE_ITEM,
    DELETE_ITEM
}
