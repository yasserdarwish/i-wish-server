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
import java.util.ArrayList;
import java.util.List;

public class Database {

public static Connection getConnection() throws SQLException {

    return DriverManager.getConnection(
        "jdbc:derby://localhost:1527/I-Wish DB",
        "root",
        "root"
    );

}
    
}