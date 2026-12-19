/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.DAO;

import com.iwish.App;
import com.iwish.Database.Database;
import com.iwish.helper.Dialog;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

/**
 *
 * @author Yasser
 */
public class UserDAO {

    public static void register(String name, String email, String password) throws SQLException {
        String sql = "Insert Into USERS (username, email, password, type) Values(?, ?, ?, 'user')";
        int result = 0;
        
        Connection connection = Database.getConnection();
        PreparedStatement statement = connection.prepareStatement(sql);

        statement.setString(1, name);
        statement.setString(2, email);
        statement.setString(3, password);

        statement.executeUpdate();
        connection.close();

    }
}
