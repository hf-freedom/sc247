package com.secondhand.swap.service;

import com.secondhand.swap.dto.DisputeRequest;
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
public class DisputeService {

    @Autowired
    private InMemoryRepository repository;

    @Autowired
    private DepositService depositService;

    @Transactional
    public Dispute createDispute(DisputeRequest request) {
        SwapOrder order = repository.findSwapOrderById(request.getOrderId());
        if (order == null) {
            throw new RuntimeException("交换单不存在");
        }

        if (order.getStatus() != SwapOrderStatus.IN_TRANSIT && order.getStatus() != SwapOrderStatus.CONFIRMED) {
            throw new RuntimeException("当前状态不能发起纠纷");
        }

        User complainant = repository.findUserById(request.getComplainantId());
        if (complainant == null) {
            throw new RuntimeException("申诉人不存在");
        }

        User respondent;
        if (request.getComplainantId().equals(order.getInitiatorId())) {
            respondent = repository.findUserById(order.getCounterpartId());
        } else {
            respondent = repository.findUserById(order.getInitiatorId());
        }

        Dispute dispute = new Dispute();
        dispute.setOrderId(request.getOrderId());
        dispute.setComplainantId(request.getComplainantId());
        dispute.setComplainantName(complainant.getName());
        dispute.setRespondentId(respondent.getId());
        dispute.setRespondentName(respondent.getName());
        dispute.setType(request.getType());
        dispute.setDescription(request.getDescription());
        dispute.setStatus(DisputeStatus.PENDING);
        dispute.setDeadline(LocalDateTime.now().plus(72, ChronoUnit.HOURS));
        dispute = repository.saveDispute(dispute);

        order.setDisputeId(dispute.getId());
        order.setStatus(SwapOrderStatus.IN_DISPUTE);
        repository.saveSwapOrder(order);

        AbnormalRecord abnormal = new AbnormalRecord();
        abnormal.setOrderId(request.getOrderId());
        abnormal.setRelatedType("DISPUTE");
        abnormal.setRelatedId(dispute.getId());
        abnormal.setAbnormalType(request.getType().name());
        abnormal.setDescription(request.getDescription());
        abnormal.setDeadline(dispute.getDeadline());
        repository.saveAbnormalRecord(abnormal);

        OperationLog log = new OperationLog();
        log.setTargetType("DISPUTE");
        log.setTargetId(dispute.getId());
        log.setOperatorId(request.getComplainantId());
        log.setOperatorName(complainant.getName());
        log.setOperation("发起纠纷");
        log.setBeforeStatus("-");
        log.setAfterStatus(DisputeStatus.PENDING.name());
        log.setRemark(request.getDescription());
        repository.saveOperationLog(log);

        return dispute;
    }

    @Transactional
    public Dispute processDispute(String disputeId, String handlerId, String result, BigDecimal deductAmount) {
        Dispute dispute = repository.findDisputeById(disputeId);
        if (dispute == null) {
            throw new RuntimeException("纠纷不存在");
        }

        if (dispute.getStatus() != DisputeStatus.PENDING && dispute.getStatus() != DisputeStatus.PROCESSING) {
            throw new RuntimeException("当前状态不能处理");
        }

        User handler = repository.findUserById(handlerId);
        if (handler == null) {
            throw new RuntimeException("处理人不存在");
        }

        String beforeStatus = dispute.getStatus().name();
        dispute.setStatus(DisputeStatus.RESOLVED);
        dispute.setHandlerId(handlerId);
        dispute.setHandlerName(handler.getName());
        dispute.setHandleResult(result);
        dispute.setDeductAmount(deductAmount);
        dispute.setResolveTime(LocalDateTime.now());
        dispute = repository.saveDispute(dispute);

        SwapOrder order = repository.findSwapOrderById(dispute.getOrderId());
        if (deductAmount != null && deductAmount.compareTo(BigDecimal.ZERO) > 0) {
            depositService.deductDeposit(dispute.getRespondentId(), deductAmount, dispute.getOrderId(), result);
        }

        if (order.getStatus() == SwapOrderStatus.IN_DISPUTE) {
            depositService.unfreezeDeposit(order.getInitiatorId(), order.getInitiatorDeposit(), order.getId());
            depositService.unfreezeDeposit(order.getCounterpartId(), order.getCounterpartDeposit(), order.getId());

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

            order.setStatus(SwapOrderStatus.CLOSED);
            repository.saveSwapOrder(order);
        }

        AbnormalRecord abnormal = repository.findUnresolvedAbnormalRecords().stream()
                .filter(a -> disputeId.equals(a.getRelatedId()))
                .findFirst()
                .orElse(null);
        if (abnormal != null) {
            abnormal.setResolved(true);
            abnormal.setResolveRemark(result);
            abnormal.setHandlerId(handlerId);
            abnormal.setHandlerName(handler.getName());
            abnormal.setResolveTime(LocalDateTime.now());
            repository.saveAbnormalRecord(abnormal);
        }

        OperationLog log = new OperationLog();
        log.setTargetType("DISPUTE");
        log.setTargetId(disputeId);
        log.setOperatorId(handlerId);
        log.setOperatorName(handler.getName());
        log.setOperation("处理纠纷");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(DisputeStatus.RESOLVED.name());
        log.setRemark("处理结果: " + result + ", 扣除金额: " + deductAmount);
        repository.saveOperationLog(log);

        return dispute;
    }

    public Dispute escalateDispute(String disputeId) {
        Dispute dispute = repository.findDisputeById(disputeId);
        if (dispute == null) {
            throw new RuntimeException("纠纷不存在");
        }

        String beforeStatus = dispute.getStatus().name();
        dispute.setStatus(DisputeStatus.ESCALATED);
        dispute = repository.saveDispute(dispute);

        OperationLog log = new OperationLog();
        log.setTargetType("DISPUTE");
        log.setTargetId(disputeId);
        log.setOperation("升级纠纷");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(DisputeStatus.ESCALATED.name());
        repository.saveOperationLog(log);

        return dispute;
    }

    public Dispute findById(String id) {
        return repository.findDisputeById(id);
    }

    public Dispute findByOrderId(String orderId) {
        return repository.findDisputeByOrderId(orderId);
    }

    public List<Dispute> findAll() {
        return repository.findAllDisputes();
    }
}
