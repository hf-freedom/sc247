package com.secondhand.swap.repository;

import com.secondhand.swap.entity.*;
import com.secondhand.swap.enums.ItemStatus;
import com.secondhand.swap.enums.RoleType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

@Component
public class InMemoryRepository {

    private final Map<String, User> users = new ConcurrentHashMap<>();
    private final Map<String, Item> items = new ConcurrentHashMap<>();
    private final Map<String, Deposit> deposits = new ConcurrentHashMap<>();
    private final Map<String, SwapOrder> swapOrders = new ConcurrentHashMap<>();
    private final Map<String, Logistics> logistics = new ConcurrentHashMap<>();
    private final Map<String, Dispute> disputes = new ConcurrentHashMap<>();
    private final Map<String, OperationLog> operationLogs = new ConcurrentHashMap<>();
    private final Map<String, AbnormalRecord> abnormalRecords = new ConcurrentHashMap<>();

    public InMemoryRepository() {
        initMockData();
    }

    private void initMockData() {
        User admin = new User();
        admin.setId("1");
        admin.setUsername("admin");
        admin.setName("管理员");
        admin.setPassword("123456");
        admin.setDepartment("管理部");
        admin.setRole(RoleType.ADMIN);
        users.put("1", admin);

        User user1 = new User();
        user1.setId("2");
        user1.setUsername("user1");
        user1.setName("张三");
        user1.setPassword("123456");
        user1.setDepartment("技术部");
        user1.setRole(RoleType.APPLICANT);
        users.put("2", user1);

        User user2 = new User();
        user2.setId("3");
        user2.setUsername("user2");
        user2.setName("李四");
        user2.setPassword("123456");
        user2.setDepartment("市场部");
        user2.setRole(RoleType.APPLICANT);
        users.put("3", user2);

        User approver = new User();
        approver.setId("4");
        approver.setUsername("approver");
        approver.setName("王五");
        approver.setPassword("123456");
        approver.setDepartment("审核部");
        approver.setRole(RoleType.APPROVER);
        users.put("4", approver);

        Deposit deposit1 = new Deposit();
        deposit1.setId("d1");
        deposit1.setUserId("2");
        deposit1.setUserName("张三");
        deposit1.setAmount(new BigDecimal("5000"));
        deposits.put("d1", deposit1);

        Deposit deposit2 = new Deposit();
        deposit2.setId("d2");
        deposit2.setUserId("3");
        deposit2.setUserName("李四");
        deposit2.setAmount(new BigDecimal("8000"));
        deposits.put("d2", deposit2);

        Item item1 = new Item();
        item1.setId("i1");
        item1.setName("iPhone 13");
        item1.setDescription("9成新，使用1年，无明显划痕");
        item1.setCategory("电子产品");
        item1.setOriginalPrice(new BigDecimal("6999"));
        item1.setEstimatedValue(new BigDecimal("3500"));
        item1.setOwnerId("2");
        item1.setOwnerName("张三");
        item1.setStatus(ItemStatus.AVAILABLE);
        items.put("i1", item1);

        Item item2 = new Item();
        item2.setId("i2");
        item2.setName("MacBook Pro");
        item2.setDescription("8成新，使用2年");
        item2.setCategory("电子产品");
        item2.setOriginalPrice(new BigDecimal("12999"));
        item2.setEstimatedValue(new BigDecimal("6000"));
        item2.setOwnerId("3");
        item2.setOwnerName("李四");
        item2.setStatus(ItemStatus.AVAILABLE);
        items.put("i2", item2);

        Item item3 = new Item();
        item3.setId("i3");
        item3.setName("山地自行车");
        item3.setDescription("品牌自行车，骑行半年");
        item3.setCategory("运动户外");
        item3.setOriginalPrice(new BigDecimal("2999"));
        item3.setOwnerId("2");
        item3.setOwnerName("张三");
        item3.setStatus(ItemStatus.PENDING_REVIEW);
        items.put("i3", item3);
    }

    public User saveUser(User user) {
        if (user.getId() == null) {
            user.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        users.put(user.getId(), user);
        return user;
    }

    public User findUserById(String id) {
        return users.get(id);
    }

    public List<User> findAllUsers() {
        return users.values().stream().collect(Collectors.toList());
    }

    public Item saveItem(Item item) {
        if (item.getId() == null) {
            item.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        item.setUpdateTime(LocalDateTime.now());
        items.put(item.getId(), item);
        return item;
    }

    public Item findItemById(String id) {
        return items.get(id);
    }

    public List<Item> findAllItems() {
        return items.values().stream().collect(Collectors.toList());
    }

    public List<Item> findItemsByOwnerId(String ownerId) {
        return items.values().stream()
                .filter(item -> ownerId.equals(item.getOwnerId()))
                .collect(Collectors.toList());
    }

    public Deposit saveDeposit(Deposit deposit) {
        if (deposit.getId() == null) {
            deposit.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        deposit.setUpdateTime(LocalDateTime.now());
        deposits.put(deposit.getId(), deposit);
        return deposit;
    }

    public Deposit findDepositById(String id) {
        return deposits.get(id);
    }

    public Deposit findDepositByUserId(String userId) {
        return deposits.values().stream()
                .filter(d -> userId.equals(d.getUserId()))
                .findFirst()
                .orElse(null);
    }

    public List<Deposit> findAllDeposits() {
        return deposits.values().stream().collect(Collectors.toList());
    }

    public SwapOrder saveSwapOrder(SwapOrder order) {
        if (order.getId() == null) {
            order.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        if (order.getOrderNo() == null) {
            order.setOrderNo(com.secondhand.swap.util.IdGenerator.generateOrderNo());
        }
        order.setUpdateTime(LocalDateTime.now());
        swapOrders.put(order.getId(), order);
        return order;
    }

    public SwapOrder findSwapOrderById(String id) {
        return swapOrders.get(id);
    }

    public List<SwapOrder> findAllSwapOrders() {
        return swapOrders.values().stream().collect(Collectors.toList());
    }

    public List<SwapOrder> findSwapOrdersByUserId(String userId) {
        return swapOrders.values().stream()
                .filter(o -> userId.equals(o.getInitiatorId()) || userId.equals(o.getCounterpartId()))
                .collect(Collectors.toList());
    }

    public Logistics saveLogistics(Logistics logistics) {
        if (logistics.getId() == null) {
            logistics.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        logistics.setUpdateTime(LocalDateTime.now());
        this.logistics.put(logistics.getId(), logistics);
        return logistics;
    }

    public Logistics findLogisticsById(String id) {
        return logistics.get(id);
    }

    public Logistics findLogisticsByOrderId(String orderId) {
        return logistics.values().stream()
                .filter(l -> orderId.equals(l.getOrderId()))
                .findFirst()
                .orElse(null);
    }

    public List<Logistics> findAllLogistics() {
        return logistics.values().stream().collect(Collectors.toList());
    }

    public Dispute saveDispute(Dispute dispute) {
        if (dispute.getId() == null) {
            dispute.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        dispute.setUpdateTime(LocalDateTime.now());
        disputes.put(dispute.getId(), dispute);
        return dispute;
    }

    public Dispute findDisputeById(String id) {
        return disputes.get(id);
    }

    public Dispute findDisputeByOrderId(String orderId) {
        return disputes.values().stream()
                .filter(d -> orderId.equals(d.getOrderId()))
                .findFirst()
                .orElse(null);
    }

    public List<Dispute> findAllDisputes() {
        return disputes.values().stream().collect(Collectors.toList());
    }

    public OperationLog saveOperationLog(OperationLog log) {
        if (log.getId() == null) {
            log.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        operationLogs.put(log.getId(), log);
        return log;
    }

    public List<OperationLog> findLogsByTarget(String targetType, String targetId) {
        return operationLogs.values().stream()
                .filter(l -> targetType.equals(l.getTargetType()) && targetId.equals(l.getTargetId()))
                .sorted((a, b) -> b.getCreateTime().compareTo(a.getCreateTime()))
                .collect(Collectors.toList());
    }

    public List<OperationLog> findAllOperationLogs() {
        return operationLogs.values().stream().collect(Collectors.toList());
    }

    public AbnormalRecord saveAbnormalRecord(AbnormalRecord record) {
        if (record.getId() == null) {
            record.setId(com.secondhand.swap.util.IdGenerator.generateId());
        }
        abnormalRecords.put(record.getId(), record);
        return record;
    }

    public AbnormalRecord findAbnormalRecordById(String id) {
        return abnormalRecords.get(id);
    }

    public List<AbnormalRecord> findAllAbnormalRecords() {
        return abnormalRecords.values().stream().collect(Collectors.toList());
    }

    public List<AbnormalRecord> findUnresolvedAbnormalRecords() {
        return abnormalRecords.values().stream()
                .filter(r -> !r.getResolved())
                .collect(Collectors.toList());
    }
}
