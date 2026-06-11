package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.FeedingPoint;
import com.catcare.entity.FeedingRecord;
import com.catcare.entity.FeedingTask;
import com.catcare.entity.InventoryFlow;
import com.catcare.entity.InventoryItem;
import com.catcare.entity.User;
import com.catcare.mapper.FeedingPointMapper;
import com.catcare.mapper.FeedingRecordMapper;
import com.catcare.mapper.FeedingTaskMapper;
import com.catcare.mapper.InventoryFlowMapper;
import com.catcare.mapper.InventoryItemMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;

@Service
@Transactional
public class FeedingService {

    @Autowired
    private FeedingPointMapper feedingPointMapper;

    @Autowired
    private FeedingTaskMapper feedingTaskMapper;

    @Autowired
    private FeedingRecordMapper feedingRecordMapper;

    @Autowired
    private InventoryItemMapper inventoryItemMapper;

    @Autowired
    private InventoryFlowMapper inventoryFlowMapper;

    @Cacheable(cacheNames = "feedingPoints", key = "'all'")
    public List<FeedingPoint> listPoints() {
        return feedingPointMapper.selectList(
            new LambdaQueryWrapper<FeedingPoint>().orderByDesc(FeedingPoint::getCreatedAt)
        );
    }

    @CacheEvict(cacheNames = {"feedingPoints", "dashboardFeeding"}, allEntries = true)
    public FeedingPoint createPoint(FeedingPoint point, User creator) {
        point.setCreatedBy(creator.getId());
        feedingPointMapper.insert(point);
        return point;
    }

    @CacheEvict(cacheNames = {"feedingPoints", "dashboardFeeding"}, allEntries = true)
    public FeedingPoint updatePoint(Long pointId, FeedingPoint update) {
        FeedingPoint point = getPointById(pointId);
        point.setName(update.getName());
        point.setLocation(update.getLocation());
        point.setLatitude(update.getLatitude());
        point.setLongitude(update.getLongitude());
        point.setDescription(update.getDescription());
        feedingPointMapper.updateById(point);
        return point;
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public FeedingTask createTask(FeedingTask task, User creator) {
        getPointById(task.getPointId());
        task.setCreatedBy(creator.getId());
        task.setStatus(FeedingTask.TaskStatus.PENDING);
        feedingTaskMapper.insert(task);
        return task;
    }

    public IPage<FeedingTask> listTasks(FeedingTask.TaskStatus status, LocalDate taskDate, int page, int size) {
        Page<FeedingTask> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<FeedingTask> wrapper = new LambdaQueryWrapper<FeedingTask>()
            .orderByAsc(FeedingTask::getTaskDate)
            .orderByDesc(FeedingTask::getCreatedAt);
        if (status != null) {
            wrapper.eq(FeedingTask::getStatus, status);
        }
        if (taskDate != null) {
            wrapper.eq(FeedingTask::getTaskDate, taskDate);
        }
        return feedingTaskMapper.selectPage(mpPage, wrapper);
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public FeedingTask claimTask(Long taskId, User user) {
        FeedingTask task = getTaskById(taskId);
        if (task.getStatus() != FeedingTask.TaskStatus.PENDING) {
            throw new RuntimeException("Task is not claimable");
        }
        task.setStatus(FeedingTask.TaskStatus.CLAIMED);
        task.setClaimerId(user.getId());
        feedingTaskMapper.updateById(task);
        return task;
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public FeedingTask completeTask(Long taskId, User user) {
        FeedingTask task = getTaskById(taskId);
        if (task.getStatus() != FeedingTask.TaskStatus.CLAIMED) {
            throw new RuntimeException("Task is not in claimed status");
        }
        boolean isAdmin = user.getRole() == User.Role.ADMIN;
        if (!isAdmin && !Objects.equals(task.getClaimerId(), user.getId())) {
            throw new RuntimeException("Only claimer can complete this task");
        }
        task.setStatus(FeedingTask.TaskStatus.COMPLETED);
        feedingTaskMapper.updateById(task);
        return task;
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public FeedingRecord createRecord(FeedingRecord record, User operator) {
        FeedingTask task = getTaskById(record.getTaskId());
        if (task.getStatus() == FeedingTask.TaskStatus.CANCELLED) {
            throw new RuntimeException("Task has been cancelled");
        }

        boolean isAdmin = operator.getRole() == User.Role.ADMIN;
        if (task.getClaimerId() != null && !Objects.equals(task.getClaimerId(), operator.getId()) && !isAdmin) {
            throw new RuntimeException("Only claimer can submit feeding record");
        }

        record.setOperatorId(operator.getId());
        if (record.getRecordTime() == null) {
            record.setRecordTime(LocalDateTime.now());
        }
        feedingRecordMapper.insert(record);

        if (task.getStatus() != FeedingTask.TaskStatus.COMPLETED) {
            task.setStatus(FeedingTask.TaskStatus.COMPLETED);
            if (task.getClaimerId() == null) {
                task.setClaimerId(operator.getId());
            }
            feedingTaskMapper.updateById(task);
        }

        return record;
    }

    public IPage<FeedingRecord> listRecords(Long taskId, int page, int size) {
        Page<FeedingRecord> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<FeedingRecord> wrapper = new LambdaQueryWrapper<FeedingRecord>()
            .orderByDesc(FeedingRecord::getRecordTime)
            .orderByDesc(FeedingRecord::getCreatedAt);
        if (taskId != null) {
            wrapper.eq(FeedingRecord::getTaskId, taskId);
        }
        return feedingRecordMapper.selectPage(mpPage, wrapper);
    }

    public List<InventoryItem> listItems() {
        return inventoryItemMapper.selectList(
            new LambdaQueryWrapper<InventoryItem>().orderByAsc(InventoryItem::getName)
        );
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public InventoryItem createItem(InventoryItem item) {
        if (item.getQuantity() == null) {
            item.setQuantity(BigDecimal.ZERO);
        }
        if (item.getWarningLine() == null) {
            item.setWarningLine(BigDecimal.ZERO);
        }
        inventoryItemMapper.insert(item);
        return item;
    }

    @CacheEvict(cacheNames = {"dashboardFeeding"}, allEntries = true)
    public InventoryFlow createFlow(Long itemId,
                                    InventoryFlow.FlowType flowType,
                                    BigDecimal changeAmount,
                                    String reason,
                                    User operator) {
        if (changeAmount == null || changeAmount.compareTo(BigDecimal.ZERO) < 0) {
            throw new RuntimeException("Change amount must be non-negative");
        }

        InventoryItem item = getItemById(itemId);
        BigDecimal beforeAmount = item.getQuantity() == null ? BigDecimal.ZERO : item.getQuantity();
        BigDecimal afterAmount;

        if (flowType == InventoryFlow.FlowType.IN) {
            afterAmount = beforeAmount.add(changeAmount);
        } else if (flowType == InventoryFlow.FlowType.OUT) {
            afterAmount = beforeAmount.subtract(changeAmount);
            if (afterAmount.compareTo(BigDecimal.ZERO) < 0) {
                throw new RuntimeException("Insufficient inventory");
            }
        } else {
            afterAmount = changeAmount;
        }

        item.setQuantity(afterAmount);
        inventoryItemMapper.updateById(item);

        InventoryFlow flow = new InventoryFlow();
        flow.setItemId(itemId);
        flow.setFlowType(flowType);
        flow.setChangeAmount(changeAmount);
        flow.setBeforeAmount(beforeAmount);
        flow.setAfterAmount(afterAmount);
        flow.setReason(reason);
        flow.setOperatorId(operator.getId());
        inventoryFlowMapper.insert(flow);
        return flow;
    }

    public IPage<InventoryFlow> listFlows(Long itemId, int page, int size) {
        Page<InventoryFlow> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<InventoryFlow> wrapper = new LambdaQueryWrapper<InventoryFlow>()
            .orderByDesc(InventoryFlow::getCreatedAt);
        if (itemId != null) {
            wrapper.eq(InventoryFlow::getItemId, itemId);
        }
        return inventoryFlowMapper.selectPage(mpPage, wrapper);
    }

    private FeedingPoint getPointById(Long pointId) {
        FeedingPoint point = feedingPointMapper.selectById(pointId);
        if (point == null) {
            throw new RuntimeException("Feeding point not found");
        }
        return point;
    }

    private FeedingTask getTaskById(Long taskId) {
        FeedingTask task = feedingTaskMapper.selectById(taskId);
        if (task == null) {
            throw new RuntimeException("Feeding task not found");
        }
        return task;
    }

    private InventoryItem getItemById(Long itemId) {
        InventoryItem item = inventoryItemMapper.selectById(itemId);
        if (item == null) {
            throw new RuntimeException("Inventory item not found");
        }
        return item;
    }
}

