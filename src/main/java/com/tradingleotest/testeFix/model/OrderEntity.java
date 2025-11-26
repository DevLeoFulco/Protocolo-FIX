package com.tradingleotest.testeFix.model;

import com.tradingleotest.testeFix.cors.OrderStatusEnum;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "orders")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OrderEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String clientId;
    private String symbol;
    private String side;
    private Double quantity;
    private Double priceLimit;

    @Enumerated(EnumType.STRING)
    private OrderStatusEnum status;

    private Instant createdAt;
    private Instant updatedAt;

}
