package com.tradingleotest.testeFix.api;

import lombok.Data;

@Data
public class OrderRequest {
    private String clientId;
    private String symbol;
    private String side;
    private Double quantity;
    private Double priceLimit;
}
