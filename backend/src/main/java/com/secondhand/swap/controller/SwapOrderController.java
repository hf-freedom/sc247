package com.secondhand.swap.controller;

import com.secondhand.swap.dto.Result;
import com.secondhand.swap.dto.SwapRequest;
import com.secondhand.swap.entity.Logistics;
import com.secondhand.swap.entity.OperationLog;
import com.secondhand.swap.entity.SwapOrder;
import com.secondhand.swap.repository.InMemoryRepository;
import com.secondhand.swap.service.SwapOrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/swap-orders")
@CrossOrigin(origins = "http://localhost:3007")
public class SwapOrderController {

    @Autowired
    private SwapOrderService swapOrderService;

    @Autowired
    private InMemoryRepository repository;

    @GetMapping
    public Result<List<SwapOrder>> getAllOrders() {
        return Result.success(swapOrderService.findAll());
    }

    @GetMapping("/{id}")
    public Result<SwapOrder> getOrderById(@PathVariable String id) {
        SwapOrder order = swapOrderService.findById(id);
        if (order == null) {
            return Result.error("交换单不存在");
        }
        return Result.success(order);
    }

    @GetMapping("/user/{userId}")
    public Result<List<SwapOrder>> getOrdersByUserId(@PathVariable String userId) {
        return Result.success(swapOrderService.findByUserId(userId));
    }

    @PostMapping
    public Result<SwapOrder> createOrder(@RequestBody SwapRequest request) {
        try {
            return Result.success(swapOrderService.createSwapOrder(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/confirm")
    public Result<SwapOrder> confirmOrder(@PathVariable String id, @RequestParam String userId, @RequestParam Boolean agreed) {
        try {
            return Result.success(swapOrderService.confirmSwap(id, userId, agreed));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/cancel")
    public Result<SwapOrder> cancelOrder(@PathVariable String id, @RequestParam String userId) {
        try {
            return Result.success(swapOrderService.cancelSwap(id, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/ship")
    public Result<Logistics> ship(@PathVariable String id, @RequestParam String userId, @RequestParam String trackingNo, @RequestParam String courierCompany) {
        try {
            return Result.success(swapOrderService.ship(id, userId, trackingNo, courierCompany));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/logistics/{logisticsId}/receive")
    public Result<SwapOrder> receive(@PathVariable String logisticsId, @RequestParam String userId) {
        try {
            return Result.success(swapOrderService.receive(logisticsId, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/logistics/{orderId}")
    public Result<List<Logistics>> getLogisticsByOrderId(@PathVariable String orderId) {
        return Result.success(repository.findAllLogistics().stream()
                .filter(l -> orderId.equals(l.getOrderId()))
                .collect(java.util.stream.Collectors.toList()));
    }

    @GetMapping("/{id}/logs")
    public Result<List<OperationLog>> getOperationLogs(@PathVariable String id) {
        return Result.success(swapOrderService.getOperationLogs(id));
    }
}
