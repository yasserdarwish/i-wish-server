package com.iwish.DAO;

import com.iwish.Database.Database;
import java.sql.*;
import com.iwish.model.ChatMessage;
import java.util.List;
import java.util.ArrayList;
import com.iwish.model.GiftChat;

public class ChatDAO {

    private static void lockTable(Connection con, String table)
            throws SQLException {

        try (Statement st = con.createStatement()) {
            st.execute("LOCK TABLE " + table + " IN EXCLUSIVE MODE");
        }
    }

    private static int insertAndGetId(PreparedStatement ps)
            throws SQLException {

        if (ps.executeUpdate() != 1) {
            throw new SQLException("Insert failed");
        }

        try (ResultSet rs = ps.getGeneratedKeys()) {

            if (rs != null && rs.next()) {
                return rs.getInt(1);
            }

            throw new SQLException("Could not retrieve generated ID");
        }
    }

    private static int findPrivateChat(
            Connection con, String user1, String user2)
            throws SQLException {

        String sql = "SELECT c.chat_id FROM Chat c "
                + "JOIN Chat_Member m1 ON c.chat_id = m1.chat_id "
                + "JOIN Chat_Member m2 ON c.chat_id = m2.chat_id "
                + "WHERE c.type = 'one2one' "
                + "AND m1.username = ? AND m2.username = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, user1);
            ps.setString(2, user2);

            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt("chat_id") : -1;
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

                chatId = insertChat(con, null, "one2one");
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

    public static ChatMessage saveMessage(
            int chatId, String sender, String message)
            throws SQLException {

        try (Connection con = Database.getConnection()) {

            con.setAutoCommit(false);

            try {

                String sql = "INSERT INTO Message "
                        + "(chat_id, sender, text) VALUES (?, ?, ?)";

                int msgId;

                try (PreparedStatement ps = con.prepareStatement(
                        sql, Statement.RETURN_GENERATED_KEYS)) {

                    ps.setInt(1, chatId);
                    ps.setString(2, sender);
                    ps.setString(3, message);

                    msgId = insertAndGetId(ps);
                }

                Timestamp timestamp;

                String timeSql = "SELECT sent_at FROM Message "
                        + "WHERE msg_id = ?";

                try (PreparedStatement ps = con.prepareStatement(timeSql)) {

                    ps.setInt(1, msgId);

                    try (ResultSet rs = ps.executeQuery()) {

                        if (!rs.next()) {
                            throw new SQLException("Message not found");
                        }

                        timestamp = rs.getTimestamp("sent_at");

                        if (timestamp == null) {
                            throw new SQLException("Message timestamp missing");
                        }
                    }
                }

                con.commit();

                return new ChatMessage(
                        msgId,
                        sender,
                        message,
                        timestamp.getTime()
                );

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private static List<ChatMessage> readMessages(
            Connection con, int chatId) throws SQLException {

        List<ChatMessage> messages = new ArrayList<>();

        String sql = "SELECT msg_id, sender, text, sent_at FROM Message "
                + "WHERE chat_id = ? ORDER BY msg_id";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Timestamp timestamp = rs.getTimestamp("sent_at");

                    messages.add(new ChatMessage(
                            rs.getInt("msg_id"),
                            rs.getString("sender"),
                            rs.getString("text"),
                            timestamp == null ? null : timestamp.getTime()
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

    public static List<GiftChat> getGiftChats(String username)
            throws SQLException {

        List<GiftChat> groups = new ArrayList<>();

        String sql = "SELECT c.chat_id, w.id AS wish_id, "
                + "i.name AS gift_name, w.username AS recipient, "
                + "w.collected_amount, i.price "
                + "FROM Chat c "
                + "JOIN Chat_Member m ON c.chat_id = m.chat_id "
                + "JOIN Wish w ON c.wish_id = w.id "
                + "JOIN Item i ON w.item_id = i.id "
                + "WHERE c.type = 'gift' "
                + "AND m.username = ? "
                + "AND w.username <> ? "
                + "AND EXISTS (SELECT 1 FROM Friendship f "
                + "WHERE f.status = 'accepted' "
                + "AND ((f.requester = m.username AND f.receiver = w.username) "
                + "OR (f.requester = w.username AND f.receiver = m.username))) "
                + "ORDER BY c.chat_id";
        try (Connection con = Database.getConnection(); PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setString(1, username);
            ps.setString(2, username);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    groups.add(new GiftChat(
                            rs.getInt("chat_id"),
                            rs.getInt("wish_id"),
                            rs.getString("gift_name"),
                            rs.getString("recipient"),
                            rs.getDouble("collected_amount"),
                            rs.getDouble("price")
                    ));
                }
            }
        }

        return groups;
    }

    private static int getOrCreateGiftChat(
            Connection con, int wishId) throws SQLException {

        String sql = "SELECT chat_id FROM Chat "
                + "WHERE wish_id = ? AND type = 'gift'";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("chat_id");
                }
            }
        }

        return insertChat(con, wishId, "gift");
    }

    private static void addMemberIfMissing(
            Connection con, int chatId, String username)
            throws SQLException {

        String sql = "SELECT username FROM Chat_Member "
                + "WHERE chat_id = ? AND username = ?";

        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, chatId);
            ps.setString(2, username);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return;
                }
            }
        }

        String insert = "INSERT INTO Chat_Member "
                + "(chat_id, username) VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(insert)) {

            ps.setInt(1, chatId);
            ps.setString(2, username);
            ps.executeUpdate();
        }
    }

    public static void synchronizeGiftChats(String username)
            throws SQLException {

        try (Connection con = Database.getConnection()) {

            con.setAutoCommit(false);

            try {
                lockTable(con, "CHAT");

                List<Integer> wishIds = new ArrayList<>();

                String sql = "SELECT DISTINCT co.wish_id "
                        + "FROM Contribution co "
                        + "JOIN Wish w ON co.wish_id = w.id "
                        + "WHERE co.username = ? "
                        + "AND w.username <> ? "
                        + "AND co.amount > 0 "
                        + "AND EXISTS (SELECT 1 FROM Friendship f "
                        + "WHERE f.status = 'accepted' "
                        + "AND ((f.requester = co.username "
                        + "AND f.receiver = w.username) "
                        + "OR (f.requester = w.username "
                        + "AND f.receiver = co.username)))";
                try (PreparedStatement ps = con.prepareStatement(sql)) {

                    ps.setString(1, username);
                    ps.setString(2, username);

                    try (ResultSet rs = ps.executeQuery()) {

                        while (rs.next()) {
                            wishIds.add(rs.getInt("wish_id"));
                        }
                    }
                }

                for (int wishId : wishIds) {

                    int chatId = getOrCreateGiftChat(con, wishId);

                    addMemberIfMissing(con, chatId, username);
                }

                con.commit();

            } catch (SQLException ex) {
                con.rollback();
                throw ex;
            }
        }
    }

    private static List<String> getGiftMembers(
            Connection con, int groupId, String username)
            throws SQLException {

        List<String> members = new ArrayList<>();

        String sql = "SELECT m.username FROM Chat c "
                + "JOIN Wish w ON c.wish_id = w.id "
                + "JOIN Chat_Member m ON c.chat_id = m.chat_id "
                + "WHERE c.chat_id = ? AND c.type = 'gift' "
                + "AND w.username <> ? "
                + "AND m.username <> w.username "
                + "AND EXISTS (SELECT 1 FROM Friendship f "
                + "WHERE f.status = 'accepted' "
                + "AND ((f.requester = m.username AND f.receiver = w.username) "
                + "OR (f.requester = w.username AND f.receiver = m.username))) "
                + "AND EXISTS (SELECT 1 FROM Chat_Member a, Friendship af "
                + "WHERE a.chat_id = c.chat_id AND a.username = ? "
                + "AND af.status = 'accepted' "
                + "AND ((af.requester = a.username AND af.receiver = w.username) "
                + "OR (af.requester = w.username AND af.receiver = a.username)))";
        try (PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, groupId);
            ps.setString(2, username);
            ps.setString(3, username);

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    members.add(rs.getString("username"));
                }
            }
        }

        return members;
    }

    public static List<String> getGiftMembers(
            int groupId, String username) throws SQLException {

        try (Connection con = Database.getConnection()) {

            return getGiftMembers(con, groupId, username);
        }
    }

    public static List<ChatMessage> getGroupMessages(
            int groupId, String username) throws SQLException {

        try (Connection con = Database.getConnection()) {

            if (!getGiftMembers(con, groupId, username)
                    .contains(username)) {

                throw new SecurityException(
                        "Invalid group or membership");
            }

            return readMessages(con, groupId);
        }
    }

    private static int insertChat(
            Connection con, Integer wishId, String type)
            throws SQLException {

        String sql = "INSERT INTO Chat(wish_id, type) "
                + "VALUES (?, ?)";

        try (PreparedStatement ps = con.prepareStatement(
                sql, Statement.RETURN_GENERATED_KEYS)) {

            if (wishId == null) {
                ps.setNull(1, Types.INTEGER);
            } else {
                ps.setInt(1, wishId);
            }

            ps.setString(2, type);

            return insertAndGetId(ps);
        }
    }
}
