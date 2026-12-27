/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package com.mycompany.wishiserver.model;

import java.time.LocalDateTime;

/**
 *
 * @author Abo Alkhair
 */
public class Purchase {
    private int wishId;
    private LocalDateTime completedAt;
    

    public Purchase() {
    }

    public Purchase(int wishId, LocalDateTime completedAt) {
        this.wishId = wishId;
        this.completedAt = completedAt;
        
    }

    public int getWishId() {
        return wishId;
    }

    public void setWishId(int wishId) {
        this.wishId = wishId;
    }

    public LocalDateTime getCompletedAt() {
        return completedAt;
    }

    public void setCompletedAt(LocalDateTime completedAt) {
        this.completedAt = completedAt;
    }

   
}
