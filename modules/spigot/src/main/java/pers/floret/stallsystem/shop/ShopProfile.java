package pers.floret.stallsystem.shop;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

/**
 * StallSystem
 * pers.floret.stallsystem.shop
 *
 * @author Floret
 * @since 2024/4/17 10:58
 */
@Data
@AllArgsConstructor
public class ShopProfile {
    private UUID owner;
    private String shopKey;
    private double vault;
    private int points;
    private String shopItem;
}
