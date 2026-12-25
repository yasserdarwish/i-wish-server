package com.iwish.DAO;

import com.iwish.Database.Database;
import java.sql.*;
import com.iwish.model.ChatMessage;
import java.util.List;
import java.util.ArrayList;

public class ChatDAO {

    private static void lockTable(Connection con, String table)
            throws SQLException {

        try (Statement st = con.createStatement()) {
            st.execute("LOCK TABLE " + table + " IN EXCLUSIVE MODE");
        }
    }

    private static int nextId(Connection con, String table, String column)
            throws SQLException {

        String sql = "SELECT MAX(" + column + ") FROM " + table;

        try (Statement st = con.createStatement(); ResultSet rs = st.executeQuery(sql)) {

            rs.next();
            return rs.getInt(1) + 1;
        }
    }

    private static int findPrivateChat(
            Connection con, String user1, String user2)
            throws SQLException {

        String sql = "SELECT c.id FROM Chat c "
                + "JOIN Chat_Member m1 ON c.id = m1.chat_id "
                + "JOIN Chat_Member m2 ON c.id = m2.chat_id "
                + "WHERE c.type = 'One2One' "
                + "AND m1.username = ? AND m2.username = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user1);
            ps.setString(2, user2);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("id") : -1;
            }
        }
    }

    public static int getOrCreatePrivateChat(
            String user1, String user2) throws SQLException {

        try (Connection con = Database.getConnection()) {

            con.setAutoCommit(false);

            try {
                lockTable(con, "CHAT");

                int chatId = findPrivateChat(con, user1, user2);

                if (chatId != -1) {
                    con.commit();
                    return chatId;
                }

                chatId = nextId(con, "CHAT", "ID");

                String sql = "INSERT INTO Chat "
                        + "(id, wish_id, type, created_at) "
                        + "VALUES (?, NULL, 'One2One', CURRENT_TIMESTAMP)";

                try (PreparedStatement ps = con.prepareStatement(sql)) {
                    ps.setInt(1, chatId);
                    ps.executeUpdate();
                }

                String memberSql = "INSERT INTO Chat_Member "
                        + "(chat_id, username) VALUES (?, ?)";

                try (PreparedStatement ps = con.prepareStatement(memberSql)) {

                    ps.setInt(1, chatId);
                    ps.setString(2, user1);
                    ps.executeUpdate();

                    ps.setString(2, user2);
                    ps.executeUpdate();
                }

                con.commit();
                return chatId;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    public static int saveMessage(
            int chatId, String sender, String message)
            throws SQLException {

        try (Connection con = Database.getConnection()) {

            con.setAutoCommit(false);

            try {
                lockTable(con, "MESSAGE");

                int msgId = nextId(con, "MESSAGE", "MSG_ID");

                String sql = "INSERT INTO Message "
                        + "(msg_id, chat_id, sender, text, sent_at) "
                        + "VALUES (?, ?, ?, ?, CURRENT_TIMESTAMP)";

                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setInt(1, msgId);
                    ps.setInt(2, chatId);
                    ps.setString(3, sender);
                    ps.setString(4, message);

                    ps.executeUpdate();
                }

                con.commit();
                return msgId;

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private static List<ChatMessage> readMessages(
            Connection con, int chatId) throws SQLException {

        List<ChatMessage> messages = new ArrayList<>();

        String sql = "SELECT msg_id, sender, text FROM Message "
                + "WHERE chat_id = ? ORDER BY msg_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    messages.add(new ChatMessage(
                            rs.getInt("msg_id"),
                            rs.getString("sender"),
                            rs.getString("text")
                    ));
                }
            }
        }

        return messages;
    }

    public static List<ChatMessage> getPrivateMessages(
            String user1, String user2) throws SQLException {

        try (Connection con = Database.getConnection()) {

            int chatId = findPrivateChat(con, user1, user2);

            if (chatId == -1) {
                return new ArrayList<>();
            }

            return readMessages(con, chatId);
        }
    }
}
