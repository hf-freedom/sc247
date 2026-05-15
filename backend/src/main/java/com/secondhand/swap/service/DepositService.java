package com.secondhand.swap.service;

import com.secondhand.swap.entity.Deposit;
import com.secondhand.swap.entity.OperationLog;
import com.secondhand.swap.enums.DepositStatus;
import com.secondhand.swap.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DepositService {

    @Autowired
    private InMemoryRepository repository;

    public Deposit findByUserId(String userId) {
        return repository.findDepositByUserId(userId);
    }

    public Deposit recharge(String userId, BigDecimal amount) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            deposit = new Deposit();
            deposit.setUserId(userId);
        }

        String beforeStatus = deposit.getStatus().name();
        BigDecimal beforeAmount = deposit.getAmount();

        deposit.setAmount(deposit.getAmount().add(amount));
        deposit = repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("充值");
        log.setBeforeStatus(beforeStatus + " - " + beforeAmount);
        log.setAfterStatus(deposit.getStatus().name() + " - " + deposit.getAmount());
        log.setRemark("充值金额: " + amount);
        repository.saveOperationLog(log);

        return deposit;
    }

    public void freezeDeposit(String userId, BigDecimal amount, String orderId) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            throw new RuntimeException("保证金账户不存在");
        }
        if (deposit.getAvailableAmount().compareTo(amount) < 0) {
            throw new RuntimeException("保证金余额不足");
        }

        String beforeStatus = deposit.getStatus().name();
        deposit.setFrozenAmount(deposit.getFrozenAmount().add(amount));
        deposit.setStatus(DepositStatus.FROZEN);
        deposit.setRelatedOrderId(orderId);
        repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("冻结保证金");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(DepositStatus.FROZEN.name());
        log.setRemark("冻结金额: " + amount + ", 订单: " + orderId);
        repository.saveOperationLog(log);
    }

    public void unfreezeDeposit(String userId, BigDecimal amount, String orderId) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            throw new RuntimeException("保证金账户不存在");
        }

        String beforeStatus = deposit.getStatus().name();
        deposit.setFrozenAmount(deposit.getFrozenAmount().subtract(amount));
        if (deposit.getFrozenAmount().compareTo(BigDecimal.ZERO) == 0) {
            deposit.setStatus(DepositStatus.AVAILABLE);
            deposit.setRelatedOrderId(null);
        }
        repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("解冻保证金");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(deposit.getStatus().name());
        log.setRemark("解冻金额: " + amount);
        repository.saveOperationLog(log);
    }

    public void occupyDeposit(String userId, BigDecimal amount, String orderId) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            throw new RuntimeException("保证金账户不存在");
        }

        String beforeStatus = deposit.getStatus().name();
        deposit.setFrozenAmount(deposit.getFrozenAmount().subtract(amount));
        deposit.setOccupiedAmount(deposit.getOccupiedAmount().add(amount));
        deposit.setStatus(DepositStatus.OCCUPIED);
        repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("占用保证金");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(DepositStatus.OCCUPIED.name());
        log.setRemark("占用金额: " + amount + ", 订单: " + orderId);
        repository.saveOperationLog(log);
    }

    public BigDecimal deductDeposit(String userId, BigDecimal amount, String orderId, String remark) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            throw new RuntimeException("保证金账户不存在");
        }

        String beforeStatus = deposit.getStatus().name();
        BigDecimal actualDeduct = amount.min(deposit.getOccupiedAmount());
        deposit.setAmount(deposit.getAmount().subtract(actualDeduct));
        deposit.setOccupiedAmount(deposit.getOccupiedAmount().subtract(actualDeduct));
        if (deposit.getOccupiedAmount().compareTo(BigDecimal.ZERO) == 0) {
            deposit.setStatus(DepositStatus.AVAILABLE);
        }
        repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("扣除保证金");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(deposit.getStatus().name());
        log.setRemark("扣除金额: " + actualDeduct + ", 原因: " + remark);
        repository.saveOperationLog(log);

        return actualDeduct;
    }

    public void releaseDeposit(String userId, BigDecimal amount, String orderId) {
        Deposit deposit = repository.findDepositByUserId(userId);
        if (deposit == null) {
            throw new RuntimeException("保证金账户不存在");
        }

        String beforeStatus = deposit.getStatus().name();
        deposit.setOccupiedAmount(deposit.getOccupiedAmount().subtract(amount));
        if (deposit.getOccupiedAmount().compareTo(BigDecimal.ZERO) == 0) {
            deposit.setStatus(DepositStatus.AVAILABLE);
        }
        repository.saveDeposit(deposit);

        OperationLog log = new OperationLog();
        log.setTargetType("DEPOSIT");
        log.setTargetId(deposit.getId());
        log.setOperatorId(userId);
        log.setOperation("释放保证金");
        log.setBeforeStatus(beforeStatus);
        log.setAfterStatus(deposit.getStatus().name());
        log.setRemark("释放金额: " + amount + ", 订单: " + orderId);
        repository.saveOperationLog(log);
    }

    public List<Deposit> findAll() {
        return repository.findAllDeposits();
    }
}
