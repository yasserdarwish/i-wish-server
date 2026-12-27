/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.iwish.Database;

/**
 *
 * @author malak
 */
import com.iwish.model.Item;
import java.sql.*;

public class Database {
 private static final String URL = "jdbc:derby:iwishdb";

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, "root", "root");
    }  

}
