package com.secondhand.swap.service;

import com.secondhand.swap.dto.StatisticsVO;
import com.secondhand.swap.entity.Dispute;
import com.secondhand.swap.entity.SwapOrder;
import com.secondhand.swap.entity.User;
import com.secondhand.swap.enums.DisputeStatus;
import com.secondhand.swap.enums.SwapOrderStatus;
import com.secondhand.swap.repository.InMemoryRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class StatisticsService {

    @Autowired
    private InMemoryRepository repository;

    public StatisticsVO getOverallStatistics() {
        List<SwapOrder> allOrders = repository.findAllSwapOrders();

        StatisticsVO vo = new StatisticsVO();
        vo.setTotalOrders((long) allOrders.size());

        long completedOrders = allOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.COMPLETED)
                .count();
        vo.setCompletedOrders(completedOrders);

        long cancelledOrders = allOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.CANCELLED || o.getStatus() == SwapOrderStatus.CLOSED)
                .count();
        vo.setCancelledOrders(cancelledOrders);

        List<Dispute> allDisputes = repository.findAllDisputes();
        vo.setDisputeOrders((long) allDisputes.size());

        if (!allOrders.isEmpty()) {
            vo.setSuccessRate((double) completedOrders / allOrders.size() * 100);
            vo.setDisputeRate((double) allDisputes.size() / allOrders.size() * 100);
        } else {
            vo.setSuccessRate(0.0);
            vo.setDisputeRate(0.0);
        }

        List<SwapOrder> completedOrderList = allOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.COMPLETED && o.getCompleteTime() != null)
                .collect(Collectors.toList());

        if (!completedOrderList.isEmpty()) {
            double totalHours = 0;
            for (SwapOrder order : completedOrderList) {
                Duration duration = Duration.between(order.getCreateTime(), order.getCompleteTime());
                totalHours += duration.toHours();
            }
            vo.setAvgCycleHours(totalHours / completedOrderList.size());
        } else {
            vo.setAvgCycleHours(0.0);
        }

        BigDecimal totalDeduct = BigDecimal.ZERO;
        for (Dispute dispute : allDisputes) {
            if (dispute.getDeductAmount() != null) {
                totalDeduct = totalDeduct.add(dispute.getDeductAmount());
            }
        }
        vo.setTotalDeductAmount(totalDeduct);

        return vo;
    }

    public StatisticsVO getStatisticsByDate(LocalDateTime startDate, LocalDateTime endDate) {
        List<SwapOrder> filteredOrders = repository.findAllSwapOrders().stream()
                .filter(o -> !o.getCreateTime().isBefore(startDate) && !o.getCreateTime().isAfter(endDate))
                .collect(Collectors.toList());

        StatisticsVO vo = new StatisticsVO();
        vo.setTotalOrders((long) filteredOrders.size());

        long completedOrders = filteredOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.COMPLETED)
                .count();
        vo.setCompletedOrders(completedOrders);

        long cancelledOrders = filteredOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.CANCELLED || o.getStatus() == SwapOrderStatus.CLOSED)
                .count();
        vo.setCancelledOrders(cancelledOrders);

        List<String> orderIds = filteredOrders.stream().map(SwapOrder::getId).collect(Collectors.toList());
        List<Dispute> relatedDisputes = repository.findAllDisputes().stream()
                .filter(d -> orderIds.contains(d.getOrderId()))
                .collect(Collectors.toList());
        vo.setDisputeOrders((long) relatedDisputes.size());

        if (!filteredOrders.isEmpty()) {
            vo.setSuccessRate((double) completedOrders / filteredOrders.size() * 100);
            vo.setDisputeRate((double) relatedDisputes.size() / filteredOrders.size() * 100);
        } else {
            vo.setSuccessRate(0.0);
            vo.setDisputeRate(0.0);
        }

        BigDecimal totalDeduct = BigDecimal.ZERO;
        for (Dispute dispute : relatedDisputes) {
            if (dispute.getDeductAmount() != null) {
                totalDeduct = totalDeduct.add(dispute.getDeductAmount());
            }
        }
        vo.setTotalDeductAmount(totalDeduct);

        return vo;
    }

    public StatisticsVO getStatisticsByDepartment(String department) {
        List<SwapOrder> filteredOrders = repository.findAllSwapOrders().stream()
                .filter(o -> {
                    if (department == null || department.isEmpty()) return true;
                    User initiator = repository.findUserById(o.getInitiatorId());
                    User counterpart = repository.findUserById(o.getCounterpartId());
                    return (initiator != null && department.equals(initiator.getDepartment()))
                            || (counterpart != null && department.equals(counterpart.getDepartment()));
                })
                .collect(Collectors.toList());

        StatisticsVO vo = new StatisticsVO();
        vo.setTotalOrders((long) filteredOrders.size());

        long completedOrders = filteredOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.COMPLETED)
                .count();
        vo.setCompletedOrders(completedOrders);

        long cancelledOrders = filteredOrders.stream()
                .filter(o -> o.getStatus() == SwapOrderStatus.CANCELLED || o.getStatus() == SwapOrderStatus.CLOSED)
                .count();
        vo.setCancelledOrders(cancelledOrders);

        List<String> orderIds = filteredOrders.stream().map(SwapOrder::getId).collect(Collectors.toList());
        List<Dispute> relatedDisputes = repository.findAllDisputes().stream()
                .filter(d -> orderIds.contains(d.getOrderId()))
                .collect(Collectors.toList());
        vo.setDisputeOrders((long) relatedDisputes.size());

        if (!filteredOrders.isEmpty()) {
            vo.setSuccessRate((double) completedOrders / filteredOrders.size() * 100);
            vo.setDisputeRate((double) relatedDisputes.size() / filteredOrders.size() * 100);
        } else {
            vo.setSuccessRate(0.0);
            vo.setDisputeRate(0.0);
        }

        BigDecimal totalDeduct = BigDecimal.ZERO;
        for (Dispute dispute : relatedDisputes) {
            if (dispute.getDeductAmount() != null) {
                totalDeduct = totalDeduct.add(dispute.getDeductAmount());
            }
        }
        vo.setTotalDeductAmount(totalDeduct);

        return vo;
    }
}
