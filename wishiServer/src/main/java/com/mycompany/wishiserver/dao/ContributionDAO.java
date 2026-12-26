package com.mycompany.wishiserver.dao;

import com.mycompany.wishiserver.database.DBConnection;
import com.mycompany.wishiserver.model.Contribution;
import com.mycompany.wishiserver.model.Notification;
import com.mycompany.wishiserver.network.NotificationPusher;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class ContributionDAO {

    /*
     * creates a shared lock object that we use to prevent two threads from
     * executing the contribution transaction at the same time.
     */
    private static final Object CONTRIBUTION_LOCK = new Object();

    // ==========================================
    // SQL QUERIES
    // ==========================================

    private static final String INSERT_CONTRIBUTION = "INSERT INTO CONTRIBUTION "
            + "(amount, contributor_id, wish_id) "
            + "VALUES (?, ?, ?)";
    

    private static final String SELECT_WISH_INFO = "SELECT w.wish_id, i.name AS item_name, i.price, "
        + "wl.user_id AS owner_id, u.name AS owner_name "
        + "FROM WISH w "
        + "JOIN WISH_LIST wl ON w.wish_list_id = wl.wish_list_id "
        + "JOIN USERS u ON wl.user_id = u.user_id "
        + "JOIN ITEM i ON w.item_id = i.item_id "
        + "WHERE w.wish_id = ?";

    private static final String SELECT_TOTAL_CONTRIBUTIONS = "SELECT COALESCE(SUM(amount), 0) AS total "
            + "FROM CONTRIBUTION "
            + "WHERE wish_id = ?";

    private static final String CHECK_PURCHASE = "SELECT COUNT(*) AS purchase_count "
            + "FROM PURCHASE "
            + "WHERE wish_id = ?";

    private static final String SELECT_CONTRIBUTIONS_BY_WISH = "SELECT contribution_id, amount, contributed_at, "
            + "contributor_id, wish_id "
            + "FROM CONTRIBUTION "
            + "WHERE wish_id = ? "
            + "ORDER BY contributed_at";

    private static final String SELECT_CONTRIBUTIONS_BY_USER = "SELECT contribution_id, amount, contributed_at, "
            + "contributor_id, wish_id "
            + "FROM CONTRIBUTION "
            + "WHERE contributor_id = ? "
            + "ORDER BY contributed_at DESC";
    
      private static final String SELECT_OTHER_CONTRIBUTORS = "SELECT DISTINCT contributor_id "
            + "FROM CONTRIBUTION "
            + "WHERE wish_id = ? AND contributor_id <> ?";
    
    public static final String TYPE_WISH_COMPLETED = "WISH_COMPLETED";
    public static final String TYPE_FRIEND_CONTRIBUTION = "FRIEND_CONTRIBUTION";
    public static final String TYPE_CONTRIBUTION_COMPLETED = "CONTRIBUTION_COMPLETED";
    
    private static final String INSERT_PURCHASE = "INSERT INTO PURCHASE (wish_id) VALUES (?)";

    private static final String MARK_WISH_FULFILLED = "UPDATE WISH SET status = 'FULFILLED' WHERE wish_id = ?";

    private final NotificationDAO notificationDAO = new NotificationDAO();
    private final Consumer<List<Notification>> notificationPublisher;
    
    public ContributionDAO() {
        this(NotificationPusher::push);
    }
    public ContributionDAO(Consumer<List<Notification>> notificationPublisher) {
        this.notificationPublisher = notificationPublisher;
    }
    

    public int getWishOwnerId(int wishId) throws SQLException {

        String sql = "SELECT wl.user_id "
                + "FROM WISH w "
                + "JOIN WISH_LIST wl "
                + "ON w.wish_list_id = wl.wish_list_id "
                + "WHERE w.wish_id = ?";

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("user_id");
                }
            }
        }

        throw new SQLException("Wish not found.");
    }

    public boolean addContribution(
            int contributorId,
            int wishId,
            BigDecimal amount) throws SQLException {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Contribution amount must be greater than zero.");
        }

        if (contributorId <= 0 || wishId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid contributor or wish ID.");
        }
        List<Notification> notifications;

        synchronized (CONTRIBUTION_LOCK) {

            try (Connection con = DBConnection.getConnection()) {

                boolean previousAutoCommit = con.getAutoCommit();

                try {
                    con.setAutoCommit(false);

                    // 1. Get wish information
                    BigDecimal itemPrice;
                    int ownerId;
                    String itemName;
                    String ownerName;

                    try (PreparedStatement ps = con.prepareStatement(SELECT_WISH_INFO)) {

                        ps.setInt(1, wishId);

                        try (ResultSet rs = ps.executeQuery()) {

                            if (!rs.next()) {
                                throw new SQLException(
                                        "Wish not found.");
                            }

                            itemPrice = rs.getBigDecimal("price");
                            ownerId = rs.getInt("owner_id");
                            itemName = rs.getString("item_name");
                            ownerName = rs.getString("owner_name");
                        }
                    }

                    // 2. Contributor cannot contribute to own wish
                    if (contributorId == ownerId) {
                        throw new IllegalArgumentException(
                                "You cannot contribute to your own wish.");
                    }

                    // 3. Check if wish is already purchased
                    if (isWishPurchased(con, wishId)) {
                        throw new IllegalArgumentException(
                                "This wish has already been purchased.");
                    }

                    // 4. Get current total contributions
                    BigDecimal currentTotal = getTotalContributions(con, wishId);

                    // 5. Calculate remaining amount
                    BigDecimal remainingAmount = itemPrice.subtract(currentTotal);

                    if (remainingAmount.compareTo(BigDecimal.ZERO) <= 0) {
                        throw new IllegalArgumentException(
                                "This wish is already fully funded.");
                    }

                    // 6. Check contribution does not exceed remaining amount
                    if (amount.compareTo(remainingAmount) > 0) {
                        throw new IllegalArgumentException(
                                "Contribution exceeds the remaining amount. "
                                        + "Remaining amount: " + remainingAmount);
                    }

                    // 7. Insert contribution
                    try (PreparedStatement ps = con.prepareStatement(INSERT_CONTRIBUTION)) {

                        ps.setBigDecimal(1, amount);
                        ps.setInt(2, contributorId);
                        ps.setInt(3, wishId);

                        int rowsInserted = ps.executeUpdate();

                        if (rowsInserted != 1) {
                            throw new SQLException(
                                    "Failed to add contribution.");
                        }
                    }
                    
                    // 8. Close the wish when it is fully funded
                    BigDecimal remainingAfter = remainingAmount.subtract(amount);
                    boolean isCompleted = remainingAfter.signum() == 0;
                    if (isCompleted) {
                        executeForWish(con, INSERT_PURCHASE, wishId);
                        executeForWish(con, MARK_WISH_FULFILLED, wishId);
                    }
                    
                    // 9. Save the notifications in the same transaction
                    notifications = createContributionNotifications(
                            con, wishId, ownerId, ownerName , contributorId,
                            itemName, amount, remainingAfter, isCompleted);

                    // 10. Commit transaction
                    con.commit();

                    

                } catch (SQLException | RuntimeException ex) {

                    con.rollback();
                    throw ex;

                } finally {

                    con.setAutoCommit(previousAutoCommit);
                }
            }
        }
        // Push only after the commit, so users never hear about rolled back data
        notificationPublisher.accept(notifications);
        return true;
    }
    
    private void executeForWish(Connection con, String sql, int wishId) throws SQLException {
        try (PreparedStatement ps = con.prepareStatement(sql)) {
            ps.setInt(1, wishId);
            ps.executeUpdate();
        }
    }

    public BigDecimal getTotalContributions(int wishId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            return getTotalContributions(con, wishId);
        }
    }

    private BigDecimal getTotalContributions(
            Connection con,
            int wishId) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(SELECT_TOTAL_CONTRIBUTIONS)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("total");
                }
            }
        }

        return BigDecimal.ZERO;
    }

    public BigDecimal getRemainingAmount(int wishId)
            throws SQLException {

        try (Connection con = DBConnection.getConnection()) {

            BigDecimal itemPrice = getItemPrice(con, wishId);

            BigDecimal totalContributions = getTotalContributions(con, wishId);

            BigDecimal remaining = itemPrice.subtract(totalContributions);

            return remaining.max(BigDecimal.ZERO);
        }
    }

    private BigDecimal getItemPrice(
            Connection con,
            int wishId) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(SELECT_WISH_INFO)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getBigDecimal("price");
                }
            }
        }

        throw new SQLException("Wish not found.");
    }

    private boolean isWishPurchased(
            Connection con,
            int wishId) throws SQLException {

        try (PreparedStatement ps = con.prepareStatement(CHECK_PURCHASE)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                if (rs.next()) {
                    return rs.getInt("purchase_count") > 0;
                }
            }
        }

        return false;
    }

    public List<Contribution> getContributionsByWishId(int wishId)
            throws SQLException {

        List<Contribution> contributions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_CONTRIBUTIONS_BY_WISH)) {

            ps.setInt(1, wishId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Contribution contribution = mapContribution(rs);

                    contributions.add(contribution);
                }
            }
        }

        return contributions;
    }

    public List<Contribution> getMyContributions(int userId)
            throws SQLException {

        List<Contribution> contributions = new ArrayList<>();

        try (Connection con = DBConnection.getConnection();
                PreparedStatement ps = con.prepareStatement(SELECT_CONTRIBUTIONS_BY_USER)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    Contribution contribution = mapContribution(rs);

                    contributions.add(contribution);
                }
            }
        }

        return contributions;
    }

    private Contribution mapContribution(ResultSet rs)
            throws SQLException {

        Contribution contribution = new Contribution();

        contribution.setContributionId(
                rs.getInt("contribution_id"));

        contribution.setAmount(
                rs.getBigDecimal("amount"));

        Timestamp contributedAt = rs.getTimestamp("contributed_at");
        contribution.setContributedAt(
                contributedAt == null ? null : contributedAt.toLocalDateTime());

        contribution.setContributorId(
                rs.getInt("contributor_id"));

        contribution.setWishId(
                rs.getInt("wish_id"));

        return contribution;
    }
    
   
     private List<Notification> createContributionNotifications(
            Connection con,
            int wishId,
            int ownerId,
            String ownerName,
            int currentContributorId,
            String itemName,
            BigDecimal amount,
            BigDecimal remainingAfter,
            boolean isCompleted) throws SQLException {

        List<Notification> created = new ArrayList<>();
       String wish = "**" + ownerName + "**'s wish \"" + itemName + "\"";

        // Scenario 1: Notify the wish owner when contribution reaches 100%
        if (isCompleted) {
            String ownerMessage = "Your wish \"" + itemName + "\" is now complete!";
            created.add(notificationDAO.insertNotification(
                    con, ownerId, wishId, TYPE_WISH_COMPLETED, ownerMessage));
        }

        // Scenario 2: Notify all other contributors following this wish
        List<Integer> otherContributors = getOtherContributorIds(con, wishId, currentContributorId);
        if (!otherContributors.isEmpty()) {
            String contributorType = isCompleted
                    ? TYPE_CONTRIBUTION_COMPLETED
                    : TYPE_FRIEND_CONTRIBUTION;

            String contributorMessage = isCompleted
                    ?  wish + "A friend contributed " + amount + " EGP and completed \"" + itemName + "\"!"
                    : wish + "A friend contributed " + amount + " EGP to \"" + itemName
                            + "\". Remaining: " + remainingAfter + " EGP.";

            created.addAll(notificationDAO.insertNotifications(
                    con, otherContributors, wishId, contributorType, contributorMessage));
        }
        return created;
    }
    private List<Integer> getOtherContributorIds(
            Connection con,
            int wishId,
            int excludedContributorId) throws SQLException {

        List<Integer> contributorIds = new ArrayList<>();
        try (PreparedStatement ps = con.prepareStatement(SELECT_OTHER_CONTRIBUTORS)) {
            ps.setInt(1, wishId);
            ps.setInt(2, excludedContributorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    contributorIds.add(rs.getInt("contributor_id"));
                }
            }
        }
        return contributorIds;
    }
    
}