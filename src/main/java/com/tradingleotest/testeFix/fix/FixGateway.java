package com.tradingleotest.testeFix.fix;

import com.tradingleotest.testeFix.model.OrderEntity;

public interface FixGateway {
    boolean enviarOrdem(OrderEntity order);
}
