package com.secondhand.swap.service;

import com.secondhand.swap.dto.SwapRequest;
import com.secondhand.swap.entity.*;
import com.secondhand.swap.enums.*;
import com.secondhand.swap.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class SwapOrderService {

    @Autowired
    private InMemoryRepository repository;

    @Autowired
    private DepositService depositService;

    @Transactional
    public SwapOrder createSwapOrder(SwapRequest request) {
        User initiator = repository.findUserById(request.getInitiatorId());
        if (initiator == null) {
            throw new RuntimeException("发起方用户不存在");
        }
        if (initiator.getCreditScore() < 60) {
            throw new RuntimeException("用户信用分不足，无法发起交换");
        }

        User counterpart = repository.findUserById(request.getCounterpartId());
        if (counterpart == null) {
            throw new RuntimeException("对方用户不存在");
        }

        Item initiatorItem = repository.findItemById(request.getInitiatorItemId());
        if (initiatorItem == null) {
            throw new RuntimeException("发起方物品不存在");
        }
        if (initiatorItem.getStatus() != ItemStatus.AVAILABLE) {
            throw new RuntimeException("发起方物品不可交换");
        }
        if (!initiatorItem.getOwnerId().equals(request.getInitiatorId())) {
            throw new RuntimeException("发起方物品不属于该用户");
        }

        Item counterpartItem = repository.findItemById(request.getCounterpartItemId());
        if (counterpartItem == null) {
            throw new RuntimeException("对方物品不存在");
        }
        if (counterpartItem.getStatus() != ItemStatus.AVAILABLE) {
            throw new RuntimeException("对方物品不可交换");
        }

        long pendingCount = repository.findAllSwapOrders().stream()
                .filter(o -> o.getInitiatorId().equals(request.getInitiatorId())
                        && (o.getStatus() == SwapOrderStatus.PENDING_MATCH
                        || o.getStatus() == SwapOrderStatus.PENDING_CONFIRM))
                .count();
        if (pendingCount >= 3) {
            throw new RuntimeException("待处理交换申请过多，请先完成或取消现有申请");
        }

        SwapOrder order = new SwapOrder();
        order.setInitiatorId(request.getInitiatorId());
        order.setInitiatorName(initiator.getName());
        order.setInitiatorItemId(request.getInitiatorItemId());
        order.setInitiatorItemName(initiatorItem.getName());
        order.setCounterpartId(request.getCounterpartId());
        order.setCounterpartName(counterpart.getName());
        order.setCounterpartItemId(request.getCounterpartItemId());
        order.setCounterpartItemName(counterpartItem.getName());
        order.setInitiatorDeposit(request.getInitiatorDeposit());
        order.setCounterpartDeposit(request.getCounterpartDeposit());
        order.setStatus(SwapOrderStatus.PENDING_MATCH);
        order.setConfirmDeadline(LocalDateTime.now().plus(24, ChronoUnit.HOURS));
        order.setRemark(request.getRemark());
        order = repository.saveSwapOrder(order);

        OperationLog log = new OperationLog();
        log.setTargetType("SWAP_ORDER");
        log.setTargetId(order.getId());
        log.setOperatorId(request.getInitiatorId());
        log.setOperatorName(initiator.getName());
        log.setOperation("创建交换申请");
        log.setBeforeStatus("-");
        log.setAfterStatus(SwapOrderStatus.PENDING_MATCH.name());
        repository.saveOperationLog(log);

        return order;
    }

    @Transactional
    public SwapOrder confirmSwap(String orderId, String userId, Boolean agreed) {
        SwapOrder order = repository.findSwapOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("交换单不存在");
        }

        if (!order.getCounterpartId().equals(userId) && !order.getInitiatorId().equals(userId)) {
            throw new RuntimeException("无权操作此交换单");
        }

        if (order.getStatus() != SwapOrderStatus.PENDING_MATCH && order.getStatus() != SwapOrderStatus.PENDING_CONFIRM) {
            throw new RuntimeException("当前状态不能确认");
        }

        String beforeStatus = order.getStatus().name();

        if (agreed) {
            Item initiatorItem = repository.findItemById(order.getInitiatorItemId());
            Item counterpartItem = repository.findItemById(order.getCounterpartItemId());

            if (initiatorItem.getStatus() != ItemStatus.AVAILABLE || counterpartItem.getStatus() != ItemStatus.AVAILABLE) {
                throw new RuntimeException("物品状态已变化，请重新申请");
            }

            depositService.freezeDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), orderId);
            depositService.freezeDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), orderId);

            initiatorItem.setStatus(ItemStatus.LOCKED);
            repository.saveItem(initiatorItem);

            counterpartItem.setStatus(ItemStatus.LOCKED);
            repository.saveItem(counterpartItem);

            if (order.getStatus() == SwapOrderStatus.PENDING_MATCH) {
                order.setStatus(SwapOrderStatus.PENDING_CONFIRM);
                order.setConfirmDeadline(LocalDateTime.now().plus(24, ChronoUnit.HOURS));
            } else {
                order.setStatus(SwapOrderStatus.CONFIRMED);
                order.setShipDeadline(LocalDateTime.now().plus(48, ChronoUnit.HOURS));
            }
        } else {
            order.setStatus(SwapOrderStatus.CANCELLED);
        }

        order = repository.saveSwapOrder(order);

        User user = repository.findUserById(userId);
        OperationLog log = new OperationLog();
        log.setTargetType("SWAP_ORDER");
        log.setTargetId(orderId);
        log.setOperatorId(userId);
        log.setOperatorName(user.getName());
        log.setOperation(agreed ? "同意交换" : "拒绝交换");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(order.getStatus().name());
        repository.saveOperationLog(log);

        return order;
    }

    @Transactional
    public SwapOrder cancelSwap(String orderId, String userId) {
        SwapOrder order = repository.findSwapOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("交换单不存在");
        }

        if (!order.getInitiatorId().equals(userId)) {
            throw new RuntimeException("只有发起方可以取消交换");
        }

        if (order.getStatus() != SwapOrderStatus.PENDING_MATCH && order.getStatus() != SwapOrderStatus.PENDING_CONFIRM) {
            throw new RuntimeException("当前状态不能取消");
        }

        String beforeStatus = order.getStatus().name();

        if (order.getStatus() == SwapOrderStatus.PENDING_CONFIRM) {
            depositService.unfreezeDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), orderId);
            depositService.unfreezeDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), orderId);
        }

        Item initiatorItem = repository.findItemById(order.getInitiatorItemId());
        Item counterpartItem = repository.findItemById(order.getCounterpartItemId());
        if (initiatorItem.getStatus() == ItemStatus.LOCKED) {
            initiatorItem.setStatus(ItemStatus.AVAILABLE);
            repository.saveItem(initiatorItem);
        }
        if (counterpartItem.getStatus() == ItemStatus.LOCKED) {
            counterpartItem.setStatus(ItemStatus.AVAILABLE);
            repository.saveItem(counterpartItem);
        }

        order.setStatus(SwapOrderStatus.CANCELLED);
        order = repository.saveSwapOrder(order);

        User user = repository.findUserById(userId);
        OperationLog log = new OperationLog();
        log.setTargetType("SWAP_ORDER");
        log.setTargetId(orderId);
        log.setOperatorId(userId);
        log.setOperatorName(user.getName());
        log.setOperation("取消交换");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(SwapOrderStatus.CANCELLED.name());
        repository.saveOperationLog(log);

        return order;
    }

    @Transactional
    public Logistics ship(String orderId, String userId, String trackingNo, String courierCompany) {
        SwapOrder order = repository.findSwapOrderById(orderId);
        if (order == null) {
            throw new RuntimeException("交换单不存在");
        }

        if (order.getStatus() != SwapOrderStatus.CONFIRMED) {
            throw new RuntimeException("当前状态不能发货");
        }

        Item initiatorItem = repository.findItemById(order.getInitiatorItemId());
        Item counterpartItem = repository.findItemById(order.getCounterpartItemId());

        String senderId, receiverId, senderName, receiverName;
        if (order.getInitiatorId().equals(userId)) {
            senderId = order.getInitiatorId();
            senderName = order.getInitiatorName();
            receiverId = order.getCounterpartId();
            receiverName = order.getCounterpartName();
            if (initiatorItem.getStatus() != ItemStatus.LOCKED) {
                throw new RuntimeException("物品已发货");
            }
            initiatorItem.setStatus(ItemStatus.EXCHANGING);
            repository.saveItem(initiatorItem);
        } else if (order.getCounterpartId().equals(userId)) {
            senderId = order.getCounterpartId();
            senderName = order.getCounterpartName();
            receiverId = order.getInitiatorId();
            receiverName = order.getInitiatorName();
            if (counterpartItem.getStatus() != ItemStatus.LOCKED) {
                throw new RuntimeException("物品已发货");
            }
            counterpartItem.setStatus(ItemStatus.EXCHANGING);
            repository.saveItem(counterpartItem);
        } else {
            throw new RuntimeException("无权操作此交换单");
        }

        Logistics logistics = new Logistics();
        logistics.setOrderId(orderId);
        logistics.setSenderId(senderId);
        logistics.setSenderName(senderName);
        logistics.setReceiverId(receiverId);
        logistics.setReceiverName(receiverName);
        logistics.setTrackingNo(trackingNo);
        logistics.setCourierCompany(courierCompany);
        logistics.setStatus(LogisticsStatus.SHIPPED);
        logistics.setShipTime(LocalDateTime.now());
        logistics = repository.saveLogistics(logistics);

        if (order.getLogisticsId() == null) {
            order.setLogisticsId(logistics.getId());
            order.setStatus(SwapOrderStatus.IN_TRANSIT);
            repository.saveSwapOrder(order);
        }

        User user = repository.findUserById(userId);
        OperationLog log = new OperationLog();
        log.setTargetType("LOGISTICS");
        log.setTargetId(logistics.getId());
        log.setOperatorId(userId);
        log.setOperatorName(user.getName());
        log.setOperation("发货");
        log.setBeforeStatus(LogisticsStatus.PENDING_SHIP.name());
        log.setAfterStatus(LogisticsStatus.SHIPPED.name());
        log.setRemark("快递单号: " + trackingNo);
        repository.saveOperationLog(log);

        return logistics;
    }

    @Transactional
    public SwapOrder receive(String logisticsId, String userId) {
        Logistics logistics = repository.findLogisticsById(logisticsId);
        if (logistics == null) {
            throw new RuntimeException("物流记录不存在");
        }

        if (!logistics.getReceiverId().equals(userId)) {
            throw new RuntimeException("只有收件人可以确认收货");
        }

        if (logistics.getStatus() != LogisticsStatus.SHIPPED && logistics.getStatus() != LogisticsStatus.IN_TRANSIT) {
            throw new RuntimeException("当前状态不能确认收货");
        }

        String beforeStatus = logistics.getStatus().name();
        logistics.setStatus(LogisticsStatus.RECEIVED);
        logistics.setReceiveTime(LocalDateTime.now());
        repository.saveLogistics(logistics);

        SwapOrder order = repository.findSwapOrderById(logistics.getOrderId());
        Item item;
        if (logistics.getSenderId().equals(order.getInitiatorId())) {
            item = repository.findItemById(order.getInitiatorItemId());
            item.setOwnerId(order.getCounterpartId());
            item.setOwnerName(order.getCounterpartName());
        } else {
            item = repository.findItemById(order.getCounterpartItemId());
            item.setOwnerId(order.getInitiatorId());
            item.setOwnerName(order.getInitiatorName());
        }
        item.setStatus(ItemStatus.EXCHANGED);
        repository.saveItem(item);

        Logistics otherLogistics = repository.findAllLogistics().stream()
                .filter(l -> l.getOrderId().equals(order.getId()) && !l.getId().equals(logisticsId))
                .findFirst()
                .orElse(null);

        if (otherLogistics != null && otherLogistics.getStatus() == LogisticsStatus.RECEIVED) {
            depositService.occupyDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), order.getId());
            depositService.occupyDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), order.getId());

            depositService.releaseDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), order.getId());
            depositService.releaseDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), order.getId());

            order.setStatus(SwapOrderStatus.COMPLETED);
            order.setCompleteTime(LocalDateTime.now());
            repository.saveSwapOrder(order);
        }

        User user = repository.findUserById(userId);
        OperationLog log = new OperationLog();
        log.setTargetType("LOGISTICS");
        log.setTargetId(logisticsId);
        log.setOperatorId(userId);
        log.setOperatorName(user.getName());
        log.setOperation("确认收货");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(LogisticsStatus.RECEIVED.name());
        repository.saveOperationLog(log);

        return order;
    }

    public SwapOrder findById(String id) {
        return repository.findSwapOrderById(id);
    }

    public List<SwapOrder> findAll() {
        return repository.findAllSwapOrders();
    }

    public List<SwapOrder> findByUserId(String userId) {
        return repository.findSwapOrdersByUserId(userId);
    }

    public List<OperationLog> getOperationLogs(String orderId) {
        return repository.findLogsByTarget("SWAP_ORDER", orderId);
    }
}
