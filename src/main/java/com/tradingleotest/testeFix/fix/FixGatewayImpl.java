package com.tradingleotest.testeFix.fix;

import com.tradingleotest.testeFix.events.ExecutionReportEvent;
import com.tradingleotest.testeFix.model.OrderEntity;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;

import java.util.concurrent.CompletableFuture;

@Slf4j
@Component
@RequiredArgsConstructor
public class FixGatewayImpl implements FixGateway{

    private final ApplicationEventPublisher eventPublisher;

    @Override
    public boolean enviarOrdem(OrderEntity order){
        String fixMessage = montarMensagemFix(order);
        log.info("Enviando mensagem FIX: {}", fixMessage);

        CompletableFuture.runAsync(()->{
            try {
                Thread.sleep(2000); // Simula o tempo de processamento
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }

            boolean executed = order.getPriceLimit() == null || order.getPriceLimit() >= 10.0;
            String reason = executed ? "Ordem executada com sucesso" : "Preço abaixo do mínimo aceito";

            log.info("Recebido ExecutionReport da Bolsa para ordem {} (executed={}, reason={})",
                    order.getId(), executed, reason);

            eventPublisher.publishEvent(new ExecutionReportEvent(order.getId(), executed, reason));
        });
        return true;
    }

    private String montarMensagemFix(OrderEntity order){
        String side = "1";  //1-para compra, 2-para venda
        if ("SELL".equalsIgnoreCase(order.getSide())) {
            side = "2";
        }

        double quantity = order.getQuantity() != null
                ? order.getQuantity().doubleValue()
                : 0.0;

        double price = order.getPriceLimit() != null
                ? order.getPriceLimit()
                : 0.0;
        return String.format(
                "8=FIX.4.2|35=D|55=%s|54=%s|38=%.0f|44=%.2f|11=%d|10=000|",
                order.getSymbol(),
                side,
                quantity,
                price,
                order.getId()
        );
    }
}
