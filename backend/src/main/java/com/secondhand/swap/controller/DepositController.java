package com.secondhand.swap.controller;

import com.secondhand.swap.dto.Result;
import com.secondhand.swap.entity.Deposit;
import com.secondhand.swap.service.DepositService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/deposits")
@CrossOrigin(origins = "http://localhost:3007")
public class DepositController {

    @Autowired
    private DepositService depositService;

    @GetMapping
    public Result<List<Deposit>> getAllDeposits() {
        return Result.success(depositService.findAll());
    }

    @GetMapping("/user/{userId}")
    public Result<Deposit> getDepositByUserId(@PathVariable String userId) {
        Deposit deposit = depositService.findByUserId(userId);
        if (deposit == null) {
            return Result.error("保证金账户不存在");
        }
        return Result.success(deposit);
    }

    @PostMapping("/recharge")
    public Result<Deposit> recharge(@RequestParam String userId, @RequestParam BigDecimal amount) {
        try {
            return Result.success(depositService.recharge(userId, amount));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
