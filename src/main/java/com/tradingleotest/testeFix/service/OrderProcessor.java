package com.tradingleotest.testeFix.service;

import com.tradingleotest.testeFix.cors.OrderStatusEnum;
import com.tradingleotest.testeFix.events.ExecutionReportEvent;
import com.tradingleotest.testeFix.events.OrderRequestedEvent;
import com.tradingleotest.testeFix.fix.FixGateway;
import com.tradingleotest.testeFix.model.OrderEntity;
import com.tradingleotest.testeFix.model.OrderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderProcessor {

    private final OrderRepository orderRepository;
    private final FixGateway fixGateway;
    private final ApplicationEventPublisher eventPublisher;

    @Async
    @EventListener
    public void onOrderRequested(OrderRequestedEvent event){
        log.info("OrderProcessor recebeu OrderRequestedEvent para ordem {}", event.orderId());

        OrderEntity order = orderRepository.findById(event.orderId()).
                orElseThrow(()-> new IllegalArgumentException("Ordem não encontrada"));

        order.setStatus(OrderStatusEnum.EM_PROCESSAMENTO);
        order.setUpdatedAt(Instant.now());
        orderRepository.save(order);

        boolean riscoOk = validarRisco(order);

        if(!riscoOk){
            log.info("Ordem {} reprovada por risco", order.getId());
            eventPublisher.publishEvent(new ExecutionReportEvent(order.getId(), false,"Risco reprovado"));
            return;
        }

        boolean enviadaComSucesso = fixGateway.enviarOrdem(order);

        if (!enviadaComSucesso) {
            eventPublisher.publishEvent(new ExecutionReportEvent(order.getId(), false, "Falha no envio FIX"));
        } else {
            log.info("Ordem {} enviada ao FixGateway", order.getId());
        }
    }

    private boolean validarRisco(OrderEntity order){
        return order.getQuantity() <= 1000;
    }
}
