package com.mycompany.wishiserver.service;

import java.math.BigDecimal;
import java.sql.SQLException;

import com.mycompany.wishiserver.dao.ContributionDAO;
import com.mycompany.wishiserver.dao.FriendshipDAO;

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
}
