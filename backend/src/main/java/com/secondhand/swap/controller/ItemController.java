package com.secondhand.swap.controller;

import com.secondhand.swap.dto.ItemReviewRequest;
import com.secondhand.swap.dto.Result;
import com.secondhand.swap.entity.Item;
import com.secondhand.swap.entity.OperationLog;
import com.secondhand.swap.service.ItemService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/items")
@CrossOrigin(origins = "http://localhost:3007")
public class ItemController {

    @Autowired
    private ItemService itemService;

    @GetMapping
    public Result<List<Item>> getAllItems() {
        return Result.success(itemService.findAll());
    }

    @GetMapping("/{id}")
    public Result<Item> getItemById(@PathVariable String id) {
        Item item = itemService.findById(id);
        if (item == null) {
            return Result.error("物品不存在");
        }
        return Result.success(item);
    }

    @GetMapping("/owner/{ownerId}")
    public Result<List<Item>> getItemsByOwnerId(@PathVariable String ownerId) {
        return Result.success(itemService.findByOwnerId(ownerId));
    }

    @PostMapping
    public Result<Item> createItem(@RequestBody Item item) {
        try {
            return Result.success(itemService.createItem(item));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/{id}/submit")
    public Result<Item> submitForReview(@PathVariable String id, @RequestParam String userId) {
        try {
            return Result.success(itemService.submitForReview(id, userId));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/review")
    public Result<Item> review(@RequestBody ItemReviewRequest request) {
        try {
            return Result.success(itemService.review(request));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/estimate")
    public Result<BigDecimal> estimateValue(@PathVariable String id) {
        try {
            return Result.success(itemService.estimateValue(id));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/{id}/logs")
    public Result<List<OperationLog>> getOperationLogs(@PathVariable String id) {
        return Result.success(itemService.getOperationLogs(id));
    }
}
