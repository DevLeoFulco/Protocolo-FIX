package com.tradingleotest.testeFix.service;

import com.tradingleotest.testeFix.events.ExecutionReportEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ExecutionReportHandler {

    private final OrderService orderService;

    @EventListener
    public void onExecutionReport(ExecutionReportEvent event) {
        log.info("ExecutionReportHandler recebeu evento para ordem {} (executed={})", event.orderId(), event.executed());
        orderService.atualizarStatusPosExecucao(event);
    }
}
