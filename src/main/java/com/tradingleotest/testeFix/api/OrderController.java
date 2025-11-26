package com.tradingleotest.testeFix.api;

import com.tradingleotest.testeFix.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    @PostMapping
    public ResponseEntity<OrderResponse> criarOrdem(@RequestBody OrderRequest request){
        OrderResponse response = orderService.criarOrdem(request);
        return ResponseEntity.ok(response);
    }

    public ResponseEntity<OrderResponse> buscarPorId(@PathVariable Long id){
        OrderResponse response = orderService.buscarPorId(id);
        return ResponseEntity.ok(response);
    }
}
