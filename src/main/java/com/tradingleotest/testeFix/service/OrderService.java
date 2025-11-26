package com.tradingleotest.testeFix.service;

import com.tradingleotest.testeFix.api.OrderRequest;
import com.tradingleotest.testeFix.api.OrderResponse;
import com.tradingleotest.testeFix.cors.OrderStatusEnum;
import com.tradingleotest.testeFix.events.ExecutionReportEvent;
import com.tradingleotest.testeFix.events.OrderRequestedEvent;
import com.tradingleotest.testeFix.model.OrderEntity;
import com.tradingleotest.testeFix.model.OrderRepository;
import org.springframework.transaction.annotation.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Transactional
    public OrderResponse criarOrdem(OrderRequest request){
        OrderEntity order = OrderEntity.builder().
                clientId(request.getClientId()).
                symbol(request.getSymbol()).
                quantity(request.getQuantity()).
                priceLimit(request.getPriceLimit()).
                side(request.getSide()).
                status(OrderStatusEnum.RECEBIDA).
                createdAt(Instant.now()).
                updatedAt(Instant.now()).
                build();

        OrderEntity save = orderRepository.save(order);

        eventPublisher.publishEvent(new OrderRequestedEvent(save.getId()));

        return toResponse(save);
    }

    @Transactional(readOnly = true)
    public OrderResponse buscarPorId(Long id){
        OrderEntity order = orderRepository.findById(id).
                orElseThrow(()-> new IllegalArgumentException("Ordem não encontrada"));
        return toResponse(order);
    }

    @Transactional
    public void atualizarStatusPosExecucao(ExecutionReportEvent event){
        OrderEntity order = orderRepository.findById(event.orderId()).
                orElseThrow(()-> new IllegalArgumentException("Ordem não encontrada no ExecutionReport"));

        if(event.executed()){
            order.setStatus(OrderStatusEnum.EXECUTADA);
        } else {
            order.setStatus(OrderStatusEnum.REJEITADA);
        }

        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);
    }

    private OrderResponse toResponse(OrderEntity order){
        return OrderResponse.builder().
                id(order.getId()).
                clientId(order.getClientId()).
                symbol(order.getSymbol()).
                quantity(order.getQuantity()).
                priceLimit(order.getPriceLimit()).
                side(order.getSide()).
                status(order.getStatus()).
                build();
    }
}
