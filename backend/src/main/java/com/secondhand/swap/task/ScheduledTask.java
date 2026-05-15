package com.secondhand.swap.task;

import com.secondhand.swap.entity.*;
import com.secondhand.swap.enums.*;
import com.secondhand.swap.repository.InMemoryRepository;
import com.secondhand.swap.service.DepositService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class ScheduledTask {

    @Autowired
    private InMemoryRepository repository;

    @Autowired
    private DepositService depositService;

    @Scheduled(fixedRate = 60000)
    public void checkConfirmDeadline() {
        LocalDateTime now = LocalDateTime.now();
        List<SwapOrder> orders = repository.findAllSwapOrders();

        for (SwapOrder order : orders) {
            if ((order.getStatus() == SwapOrderStatus.PENDING_MATCH || order.getStatus() == SwapOrderStatus.PENDING_CONFIRM)
                    && order.getConfirmDeadline() != null && order.getConfirmDeadline().isBefore(now)) {

                String beforeStatus = order.getStatus().name();
                order.setStatus(SwapOrderStatus.CANCELLED);
                repository.saveSwapOrder(order);

                if (order.getStatus() == SwapOrderStatus.PENDING_CONFIRM) {
                    depositService.unfreezeDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), order.getId());
                    depositService.unfreezeDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), order.getId());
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

                OperationLog log = new OperationLog();
                log.setTargetType("SWAP_ORDER");
                log.setTargetId(order.getId());
                log.setOperation("系统自动取消");
                log.setBeforeStatus(beforeStatus);
                log.setAfterStatus(SwapOrderStatus.CANCELLED.name());
                log.setRemark("确认超时");
                repository.saveOperationLog(log);
            }
        }
    }

    @Scheduled(fixedRate = 60000)
    public void checkShipDeadline() {
        LocalDateTime now = LocalDateTime.now();
        List<SwapOrder> orders = repository.findAllSwapOrders();

        for (SwapOrder order : orders) {
            if (order.getStatus() == SwapOrderStatus.CONFIRMED
                    && order.getShipDeadline() != null && order.getShipDeadline().isBefore(now)) {

                AbnormalRecord abnormal = new AbnormalRecord();
                abnormal.setOrderId(order.getId());
                abnormal.setAbnormalType("SHIP_TIMEOUT");
                abnormal.setDescription("发货超时");
                abnormal.setDeadline(now.plusHours(24));
                repository.saveAbnormalRecord(abnormal);

                OperationLog log = new OperationLog();
                log.setTargetType("SWAP_ORDER");
                log.setTargetId(order.getId());
                log.setOperation("发货超时提醒");
                log.setRemark("发货已超时，请尽快处理");
                repository.saveOperationLog(log);
            }
        }
    }

    @Scheduled(fixedRate = 60000)
    public void checkDisputeDeadline() {
        LocalDateTime now = LocalDateTime.now();
        List<Dispute> disputes = repository.findAllDisputes();

        for (Dispute dispute : disputes) {
            if ((dispute.getStatus() == DisputeStatus.PENDING || dispute.getStatus() == DisputeStatus.PROCESSING)
                    && dispute.getDeadline() != null && dispute.getDeadline().isBefore(now)) {

                String beforeStatus = dispute.getStatus().name();
                dispute.setStatus(DisputeStatus.ESCALATED);
                repository.saveDispute(dispute);

                AbnormalRecord abnormal = repository.findUnresolvedAbnormalRecords().stream()
                        .filter(a -> dispute.getId().equals(a.getRelatedId()))
                        .findFirst()
                        .orElse(null);
                if (abnormal != null) {
                    abnormal.setAbnormalType("DISPUTE_ESCALATED");
                    abnormal.setDeadline(now.plusHours(48));
                    repository.saveAbnormalRecord(abnormal);
                }

                OperationLog log = new OperationLog();
                log.setTargetType("DISPUTE");
                log.setTargetId(dispute.getId());
                log.setOperation("系统自动升级");
                log.setBeforeStatus(beforeStatus);
                log.setAfterStatus(DisputeStatus.ESCALATED.name());
                log.setRemark("纠纷处理超时，自动升级");
                repository.saveOperationLog(log);
            }
        }
    }
}
