/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author Abo Alkhair
 */
public class Contribution {
    private int contributionId;
    private BigDecimal amount;
    private LocalDateTime contributedAt;
    private int contributorId;
    private int wishId;

    public Contribution() {
    }

    public Contribution(int contributionId, BigDecimal amount, LocalDateTime contributedAt, int contributorId, int wishId) {
        this.contributionId = contributionId;
        this.amount = amount;
        this.contributedAt = contributedAt;
        this.contributorId = contributorId;
        this.wishId = wishId;
    }

    public int getContributionId() {
        return contributionId;
    }

    public void setContributionId(int contributionId) {
        this.contributionId = contributionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getContributedAt() {
        return contributedAt;
    }

    public void setContributedAt(LocalDateTime contributedAt) {
        this.contributedAt = contributedAt;
    }

    public int getContributorId() {
        return contributorId;
    }

    public void setContributorId(int contributorId) {
        this.contributorId = contributorId;
    }

    public int getWishId() {
        return wishId;
    }

    public void setWishId(int wishId) {
        this.wishId = wishId;
    }
    
}
