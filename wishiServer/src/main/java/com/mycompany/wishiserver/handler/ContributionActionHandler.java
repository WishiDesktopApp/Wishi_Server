package com.mycompany.wishiserver.handler;

import com.mycompany.wishiserver.Utils.ServerLogger;
import com.mycompany.wishiserver.model.Contribution;
import com.mycompany.wishiserver.network.JsonUtil;
import com.mycompany.wishiserver.network.Request;
import com.mycompany.wishiserver.network.Response;
import com.mycompany.wishiserver.service.ContributionService;

import jakarta.json.JsonObject;
import jakarta.json.bind.Jsonb;
import jakarta.json.bind.JsonbBuilder;
import jakarta.json.bind.JsonbException;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

public class ContributionActionHandler {

    private final ContributionService contributionService;
    private static final Jsonb JSONB = JsonbBuilder.create();

    public ContributionActionHandler() {
        this.contributionService = new ContributionService();
    }

    public Response addContribution(Request request, int loggedInUserId) {

        try {

            if (loggedInUserId <= 0) {
                return new Response(false,
                        "You must be logged in.", null);
            }

            if (request == null || request.getData() == null
                    || request.getData().isBlank()) {
                return new Response(false,
                        "Invalid contribution request.", null);
            }

            JsonObject data = JSONB.fromJson(
                    request.getData(), JsonObject.class);

            int wishId = data.getInt("wishId");
            BigDecimal amount = data.getJsonNumber("amount").bigDecimalValue();

            contributionService.contribute(
                    loggedInUserId,
                    wishId,
                    amount);

            return new Response(true,
                    "Contribution added successfully.", null);

        } catch (IllegalArgumentException ex) {

            return new Response(false, ex.getMessage(), null);

        } catch (JsonbException | NullPointerException
                | ClassCastException ex) {

            return new Response(false,
                    "Invalid contribution data.", null);

        } catch (SQLException ex) {

            ex.printStackTrace();

            return new Response(false,
                    "Database error while adding contribution.", null);
        }
    }

    public Response getWishContributions(Request request, int loggedInUserId) {
        if (request == null || request.getData() == null) {
            return new Response(false, "Invalid wish.", null);
        }

        final int wishId;
        try {
            wishId = Integer.parseInt(request.getData().trim());
        } catch (NumberFormatException ex) {
            return new Response(false, "Invalid wish.", null);
        }

        try {
            List<Contribution> contributions =
                    contributionService.getContributionsForWish(loggedInUserId, wishId);
            return new Response(
                    true,
                    "Wish contributions loaded.",
                    JsonUtil.toJson(contributions)
            );
        } catch (IllegalArgumentException ex) {
            return new Response(false, ex.getMessage(), null);
        } catch (SQLException ex) {
            ServerLogger.log(
                    "ERROR",
                    "Failed to load contributions for wish #" + wishId + ": " + ex.getMessage()
            );
            return new Response(false, "Could not load wish contributions.", null);
        }
    }
}