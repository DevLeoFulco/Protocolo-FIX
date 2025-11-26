package com.tradingleotest.testeFix.events;

public record ExecutionReportEvent(Long orderId, boolean executed, String reason) {
}
