package com.example.inventory.chapter01.improved.persistence;

import com.example.inventory.chapter01.shared.InsufficientStockException;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import jakarta.persistence.Version;

/**
 * 수량을 바꾸는 길이 {@link #receive}와 {@link #remove}뿐이다. 새 기능도 이 둘을 거치므로 검사를 빠뜨릴 수 없다.
 * JPA 엔티티를 겸하므로 규칙이 여전히 영속성 계층에 있다.
 */
@Entity
@Table(name = "improved_stock", uniqueConstraints = @UniqueConstraint(columnNames = {"warehouse_id", "sku"}))
public class Stock {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "warehouse_id", nullable = false, updatable = false)
    private String warehouseId;

    @Column(nullable = false, updatable = false)
    private String sku;

    @Column(name = "on_hand", nullable = false)
    private long onHand;

    @Version
    private long version;

    protected Stock() {
    }

    public Stock(String warehouseId, String sku, long onHand) {
        if (onHand < 0) {
            throw new IllegalArgumentException("재고는 0 이상이어야 합니다: " + onHand);
        }
        this.warehouseId = warehouseId;
        this.sku = sku;
        this.onHand = onHand;
    }

    public void receive(long quantity) {
        requirePositive(quantity);
        onHand = Math.addExact(onHand, quantity);
    }

    /** 이동, 폐기처럼 재고를 줄이는 모든 기능이 쓴다. */
    public void remove(long quantity) {
        requirePositive(quantity);
        if (onHand < quantity) {
            throw new InsufficientStockException(warehouseId, sku, quantity, onHand);
        }
        onHand -= quantity;
    }

    public boolean isSoldOut() {
        return onHand == 0;
    }

    public long getOnHand() {
        return onHand;
    }

    private static void requirePositive(long quantity) {
        if (quantity <= 0) {
            throw new IllegalArgumentException("수량은 1 이상이어야 합니다: " + quantity);
        }
    }
}
