package com.secondhand.swap.controller;

import com.secondhand.swap.dto.DisputeRequest;
import com.secondhand.swap.dto.Result;
import com.secondhand.swap.entity.Dispute;
import com.secondhand.swap.service.DisputeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/disputes")
@CrossOrigin(origins = "http://localhost:3007")
public class DisputeController {

    @Autowired
    private DisputeService disputeService;

    @GetMapping
    public Result<List<Dispute>> getAllDisputes() {
        return Result.success(disputeService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Dispute> getDisputeById(@PathVariable String id) {
        Dispute dispute = disputeService.findById(id);
        if (dispute == null) {
            return Result.error("纠纷不存在");
        }
        return Result.success(dispute);
    }

    @GetMapping("/order/{orderId}")
    public Result<Dispute> getDisputeByOrderId(@PathVariable String orderId) {
        Dispute dispute = disputeService.findByOrderId(orderId);
        if (dispute == null) {
            return Result.success(null);
        }
        return Result.success(dispute);
    }

    @PostMapping
    public Result<Dispute> createDispute(@RequestBody DisputeRequest request) {
        try {
            return Result.success(disputeService.createDispute(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/process")
    public Result<Dispute> processDispute(@PathVariable String id, @RequestParam String handlerId, @RequestParam String result, @RequestParam(required = false) BigDecimal deductAmount) {
        try {
            return Result.success(disputeService.processDispute(id, handlerId, result, deductAmount));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/escalate")
    public Result<Dispute> escalateDispute(@PathVariable String id) {
        try {
            return Result.success(disputeService.escalateDispute(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
