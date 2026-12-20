/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.Database;

/**
 *
 * @author malak
 */
import com.iwish.model.User;
import java.sql.*;

public class Database {

    public static void main(String args[]) {
        new Database();
    }
public static Connection getConnection() throws SQLException {

    return DriverManager.getConnection(
        "jdbc:derby://localhost:1527/I-Wish DB",
        "root",
        "root"
    );

}
    public Database() {
        try {

            Connection con;

            con = getConnection();
              
            System.out.println("Connected Successfully!");
             con.close();

    } catch (SQLException ex) {
        ex.printStackTrace();
      }
 }
    
   public User authenticateUser(String email, String password)throws SQLException{
   String sq ="SELECT USERNAME, EMAIL, PASSWORD, TYPE FROM USERS WHERE EMAIL =? AND PASSWORD =?";
   try (Connection con = getConnection();
           PreparedStatement ps= con.prepareStatement(sq)){
           ps.setString(1,email);
           ps.setString(2, password);
            
        try(ResultSet rs =ps.executeQuery()){
        
        if(rs.next()){
            return new User(rs.getString("USERNAME"), rs.getString("EMAIL"), rs.getString("PASSWORD"), rs.getString("TYPE"));
        }}
   
   
   }
   return null;
   }
}
   
   
