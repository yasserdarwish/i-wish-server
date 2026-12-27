package com.iwish.service;

import com.google.gson.JsonObject;
import com.iwish.DAO.ContributionDAO;
import com.iwish.DAO.NotificationDAO;
import com.iwish.model.Response;
import com.iwish.util.JsonUtil;
import java.sql.SQLException;
import java.util.List;

/**
 * The rules for chipping in on a friend's wish.
 *
 * @author Yasser
 */
public class ContributionService {

    public static Response contribute(String username, int wishId, double amount) throws SQLException {

        if (username == null || username.isBlank()) {
            return new Response(false, "Invalid username", null);
        }

        if (wishId <= 0) {
            return new Response(false, "Invalid wish", null);
        }

        if (amount <= 0) {
            return new Response(false, "Enter an amount greater than zero", null);
        }

        ContributionDAO.Result result = ContributionDAO.contribute(wishId, username, amount);

        if (!result.ok) {
            return new Response(false, result.error, null);
        }

        try {
            NotificationDAO.create(
                    result.owner,
                    username + " contributed $" + money(amount) + " to " + result.itemName,
                    "Contribution",
                    null,
                    result.wishId,
                    result.itemName);

            if (result.funded) {
                NotificationDAO.create(
                        result.owner,
                        "Your " + result.itemName + " is fully funded. Your friends came through!",
                        "Gift",
                        celebrationVideo(),
                        result.wishId,
                        result.itemName);

                for (String contributor : contributors(result.wishId, result.owner)) {
                    NotificationDAO.create(contributor, "The " + result.itemName + " for " + result.owner + " is fully funded", "Gift", null,
                            result.wishId,
                            result.itemName);
                }
            }
        } catch (SQLException ignored) {
            System.getLogger(ContributionService.class.getName())
                    .log(System.Logger.Level.WARNING, "Contribution saved, notification failed", ignored);
        }

        JsonObject data = new JsonObject();
        data.addProperty("wishId", result.wishId);
        data.addProperty("price", result.price);
        data.addProperty("collectedAmount", result.collected);
        data.addProperty("remaining", Math.max(result.price - result.collected, 0));
        data.addProperty("status", result.status);
        data.addProperty("funded", result.funded);

        String message = result.funded
                ? "That completed the gift!"
                : "Contribution added";

        return new Response(true, message, data);
    }

    private static java.util.Set<String> contributors(int wishId, String owner) throws SQLException {
        java.util.Set<String> names = new java.util.LinkedHashSet<>();
        for (String[] row : ContributionDAO.getByWish(wishId)) {
            if (!row[0].equalsIgnoreCase(owner)) {
                names.add(row[0]);
            }
        }
        return names;
    }

    public static Response getContributions(int wishId) throws SQLException {

        if (wishId <= 0) {
            return new Response(false, "Invalid wish", null);
        }

        List<String[]> rows = ContributionDAO.getByWish(wishId);

        JsonObject data = new JsonObject();
        data.add("contributions", JsonUtil.toJsonTree(rows));

        return new Response(true, "Contributions retrieved", data);
    }

    private static String money(double amount) {
        return String.format("%.2f", amount);
    }

    private static String celebrationVideo() {
        return "C:\\Users\\mryas\\Desktop\\Meme.mp4";
    }
}
