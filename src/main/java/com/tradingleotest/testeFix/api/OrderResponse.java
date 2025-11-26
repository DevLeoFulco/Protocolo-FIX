package com.tradingleotest.testeFix.api;

import com.tradingleotest.testeFix.cors.OrderStatusEnum;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class OrderResponse {
    private Long id;
    private String clientId;
    private String symbol;
    private String side;
    private Double quantity;
    private Double priceLimit;
    private OrderStatusEnum status;
}
