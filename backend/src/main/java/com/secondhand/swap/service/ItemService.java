package com.secondhand.swap.service;

import com.secondhand.swap.dto.ItemReviewRequest;
import com.secondhand.swap.entity.Item;
import com.secondhand.swap.entity.OperationLog;
import com.secondhand.swap.entity.User;
import com.secondhand.swap.enums.ItemStatus;
import com.secondhand.swap.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class ItemService {

    @Autowired
    private InMemoryRepository repository;

    public Item createItem(Item item) {
        User owner = repository.findUserById(item.getOwnerId());
        if (owner == null) {
            throw new RuntimeException("用户不存在");
        }
        item.setOwnerName(owner.getName());
        item.setStatus(ItemStatus.DRAFT);
        return repository.saveItem(item);
    }

    public Item submitForReview(String itemId, String userId) {
        Item item = repository.findItemById(itemId);
        if (item == null) {
            throw new RuntimeException("物品不存在");
        }
        if (!item.getOwnerId().equals(userId)) {
            throw new RuntimeException("无权操作此物品");
        }
        if (item.getStatus() != ItemStatus.DRAFT && item.getStatus() != ItemStatus.REJECTED) {
            throw new RuntimeException("当前状态不能提交审核");
        }

        String beforeStatus = item.getStatus().name();
        item.setStatus(ItemStatus.PENDING_REVIEW);
        item = repository.saveItem(item);

        OperationLog log = new OperationLog();
        log.setTargetType("ITEM");
        log.setTargetId(itemId);
        log.setOperatorId(userId);
        log.setOperatorName(item.getOwnerName());
        log.setOperation("提交审核");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(ItemStatus.PENDING_REVIEW.name());
        repository.saveOperationLog(log);

        return item;
    }

    public Item review(ItemReviewRequest request) {
        Item item = repository.findItemById(request.getItemId());
        if (item == null) {
            throw new RuntimeException("物品不存在");
        }
        if (item.getStatus() != ItemStatus.PENDING_REVIEW) {
            throw new RuntimeException("当前状态不能审核");
        }

        User reviewer = repository.findUserById(request.getReviewerId());
        if (reviewer == null) {
            throw new RuntimeException("审核人不存在");
        }

        String beforeStatus = item.getStatus().name();
        if (request.getApproved()) {
            item.setStatus(ItemStatus.AVAILABLE);
            item.setEstimatedValue(request.getEstimatedValue());
        } else {
            item.setStatus(ItemStatus.REJECTED);
        }
        item.setReviewRemark(request.getRemark());
        item.setReviewerId(request.getReviewerId());
        item.setReviewTime(LocalDateTime.now());
        item = repository.saveItem(item);

        OperationLog log = new OperationLog();
        log.setTargetType("ITEM");
        log.setTargetId(request.getItemId());
        log.setOperatorId(request.getReviewerId());
        log.setOperatorName(reviewer.getName());
        log.setOperation(request.getApproved() ? "审核通过" : "审核拒绝");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(item.getStatus().name());
        log.setRemark(request.getRemark());
        repository.saveOperationLog(log);

        return item;
    }

    public BigDecimal estimateValue(String itemId) {
        Item item = repository.findItemById(itemId);
        if (item == null) {
            throw new RuntimeException("物品不存在");
        }
        BigDecimal estimated = item.getOriginalPrice().multiply(new BigDecimal("0.5"));
        return estimated;
    }

    public Item findById(String id) {
        return repository.findItemById(id);
    }

    public List<Item> findAll() {
        return repository.findAllItems();
    }

    public List<Item> findByOwnerId(String ownerId) {
        return repository.findItemsByOwnerId(ownerId);
    }

    public List<OperationLog> getOperationLogs(String itemId) {
        return repository.findLogsByTarget("ITEM", itemId);
    }
}
