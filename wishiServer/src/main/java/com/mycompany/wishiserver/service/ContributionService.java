package com.mycompany.wishiserver.service;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;

import com.mycompany.wishiserver.dao.ContributionDAO;
import com.mycompany.wishiserver.dao.FriendshipDAO;
import com.mycompany.wishiserver.model.Contribution;

public class ContributionService {
    private final ContributionDAO contributionDAO;
    private final FriendshipDAO friendDAO;

    public ContributionService() {
        this.contributionDAO = new ContributionDAO();
        this.friendDAO = new FriendshipDAO();
    }

    public boolean contribute(
            int contributorId,
            int wishId,
            BigDecimal amount) throws SQLException {

        if (contributorId <= 0 || wishId <= 0) {
            throw new IllegalArgumentException("Invalid user or wish ID.");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero.");
        }

        int ownerId = contributionDAO.getWishOwnerId(wishId);

        if (contributorId == ownerId) {
            throw new IllegalArgumentException(
                    "You cannot contribute to your own wish.");
        }

        if (!friendDAO.areAcceptedFriends(contributorId, ownerId)) {
            throw new IllegalArgumentException(
                    "You can only contribute to an accepted friend's wish.");
        }

        return contributionDAO.addContribution(
                contributorId, wishId, amount);
    }

    public List<Contribution> getContributionsForWish(
            int userId,
            int wishId) throws SQLException {

        if (userId <= 0 || wishId <= 0) {
            throw new IllegalArgumentException("Invalid user or wish ID.");
        }

        int ownerId = contributionDAO.getWishOwnerId(wishId);
        if (userId == ownerId || !friendDAO.areAcceptedFriends(userId, ownerId)) {
            throw new IllegalArgumentException(
                    "You can only view contributions for an accepted friend's wish.");
        }

        return contributionDAO.getContributionsByWishId(wishId);
    }
}
