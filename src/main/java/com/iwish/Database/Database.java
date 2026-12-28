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
import java.io.File;
import java.sql.*;

public class Database {

    private static final String DB_PATH =
            System.getProperty("user.dir") + File.separator + "iwish-db";

    private static final String DB_USER = "root";
    private static final String DB_PASSWORD = "root";

    public static Connection getConnection() throws SQLException {

        return DriverManager.getConnection(
                "jdbc:derby:" + DB_PATH + ";create=true",
                DB_USER,
                DB_PASSWORD);
    }

    public static void initSchema() {

        try (Connection con = getConnection()) {

            if (tableExists(con)) {
                return;
            }

            try (Statement st = con.createStatement()) {

                for (String ddl : SCHEMA) {
                    st.executeUpdate(ddl);
                }
            }

            System.out.println("Database created at " + DB_PATH);

        } catch (SQLException ex) {
            System.err.println("Could not prepare the database");
            ex.printStackTrace();
        }
    }

    private static boolean tableExists(Connection con) throws SQLException {

        try (ResultSet rs = con.getMetaData()
                .getTables(null, "ROOT", "USERS", null)) {

            return rs.next();
        }
    }
    
    private static final String[] SCHEMA = {

        "CREATE TABLE Users ("
            + "username VARCHAR(50) PRIMARY KEY, "
            + "email VARCHAR(100) NOT NULL UNIQUE, "
            + "password VARCHAR(255) NOT NULL, "
            + "type VARCHAR(10) DEFAULT 'user' NOT NULL, "
            + "CONSTRAINT CK_USERS_TYPE CHECK (type IN ('user', 'admin')))",

        "CREATE TABLE Item ("
            + "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "name VARCHAR(100) NOT NULL, "
            + "price DOUBLE NOT NULL, "
            + "path VARCHAR(500), "
            + "image BLOB)",

        "CREATE TABLE Friendship ("
            + "requester VARCHAR(50) NOT NULL, "
            + "receiver VARCHAR(50) NOT NULL, "
            + "status VARCHAR(10) DEFAULT 'pending' NOT NULL, "
            + "PRIMARY KEY (requester, receiver), "
            + "CONSTRAINT FK_FRIEND_REQUESTER FOREIGN KEY (requester) "
            + "REFERENCES Users(username) ON DELETE CASCADE, "
            + "CONSTRAINT FK_FRIEND_RECEIVER FOREIGN KEY (receiver) "
            + "REFERENCES Users(username) ON DELETE CASCADE, "
            + "CONSTRAINT CK_FRIEND_STATUS CHECK (status IN ('pending', 'accepted')), "
            + "CONSTRAINT CK_FRIEND_NOT_SELF CHECK (requester <> receiver))",

        "CREATE TABLE Wish ("
            + "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "username VARCHAR(50) NOT NULL, "
            + "item_id INT NOT NULL, "
            + "collected_amount DOUBLE DEFAULT 0 NOT NULL, "
            + "status VARCHAR(10) DEFAULT 'open' NOT NULL, "
            + "CONSTRAINT FK_WISH_USER FOREIGN KEY (username) "
            + "REFERENCES Users(username) ON DELETE CASCADE, "
            + "CONSTRAINT FK_WISH_ITEM FOREIGN KEY (item_id) "
            + "REFERENCES Item(id), "
            + "CONSTRAINT CK_WISH_STATUS CHECK (status IN ('open', 'funded')), "
            + "CONSTRAINT UQ_WISH_USER_ITEM UNIQUE (username, item_id))",

        "CREATE TABLE Contribution ("
            + "id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "wish_id INT NOT NULL, "
            + "username VARCHAR(50) NOT NULL, "
            + "amount DOUBLE NOT NULL, "
            + "CONSTRAINT FK_CONTRIB_WISH FOREIGN KEY (wish_id) "
            + "REFERENCES Wish(id) ON DELETE CASCADE, "
            + "CONSTRAINT FK_CONTRIB_USER FOREIGN KEY (username) "
            + "REFERENCES Users(username) ON DELETE CASCADE, "
            + "CONSTRAINT CK_CONTRIB_AMOUNT CHECK (amount > 0))",

        "CREATE TABLE Notification ("
            + "ntf_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "text VARCHAR(500) NOT NULL, "
            + "username VARCHAR(50) NOT NULL, "
            + "video_path VARCHAR(500), "
            + "type VARCHAR(30) NOT NULL, "
            + "is_read SMALLINT DEFAULT 0 NOT NULL, "
            + "wish_id INTEGER, "
            + "item_name VARCHAR(120), "
            + "CONSTRAINT FK_NTF_USER FOREIGN KEY (username) "
            + "REFERENCES Users(username) ON DELETE CASCADE, "
            + "CONSTRAINT CK_NTF_READ CHECK (is_read IN (0, 1)))",

        "CREATE TABLE Chat ("
            + "chat_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "wish_id INT, "
            + "type VARCHAR(10) NOT NULL, "
            + "CONSTRAINT FK_CHAT_WISH FOREIGN KEY (wish_id) "
            + "REFERENCES Wish(id) ON DELETE CASCADE, "
            + "CONSTRAINT CK_CHAT_TYPE CHECK (type IN ('gift', 'one2one')))",

        "CREATE TABLE Chat_Member ("
            + "chat_id INT NOT NULL, "
            + "username VARCHAR(50) NOT NULL, "
            + "PRIMARY KEY (chat_id, username), "
            + "CONSTRAINT FK_CM_CHAT FOREIGN KEY (chat_id) "
            + "REFERENCES Chat(chat_id) ON DELETE CASCADE, "
            + "CONSTRAINT FK_CM_USER FOREIGN KEY (username) "
            + "REFERENCES Users(username) ON DELETE CASCADE)",

        "CREATE TABLE Message ("
            + "msg_id INT GENERATED ALWAYS AS IDENTITY PRIMARY KEY, "
            + "chat_id INT NOT NULL, "
            + "sender VARCHAR(50) NOT NULL, "
            + "text VARCHAR(2000) NOT NULL, "
            + "sent_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP, "
            + "CONSTRAINT FK_MSG_CHAT FOREIGN KEY (chat_id) "
            + "REFERENCES Chat(chat_id) ON DELETE CASCADE, "
            + "CONSTRAINT FK_MSG_SENDER FOREIGN KEY (sender) "
            + "REFERENCES Users(username) ON DELETE CASCADE)"
    };

}
