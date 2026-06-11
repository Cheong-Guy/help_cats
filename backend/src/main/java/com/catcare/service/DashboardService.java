package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.catcare.dto.DashboardAdoptionResponse;
import com.catcare.dto.DashboardCatsResponse;
import com.catcare.dto.DashboardFeedingResponse;
import com.catcare.dto.DashboardRescueResponse;
import com.catcare.entity.AdoptionApplication;
import com.catcare.entity.AdoptionPost;
import com.catcare.entity.AdoptionReview;
import com.catcare.entity.Cat;
import com.catcare.entity.CatReport;
import com.catcare.entity.FeedingTask;
import com.catcare.entity.InventoryItem;
import com.catcare.entity.RescueExpense;
import com.catcare.entity.RescueTask;
import com.catcare.mapper.AdoptionApplicationMapper;
import com.catcare.mapper.AdoptionPostMapper;
import com.catcare.mapper.AdoptionReviewMapper;
import com.catcare.mapper.CatMapper;
import com.catcare.mapper.CatReportMapper;
import com.catcare.mapper.FeedingPointMapper;
import com.catcare.mapper.FeedingRecordMapper;
import com.catcare.mapper.FeedingTaskMapper;
import com.catcare.mapper.InventoryItemMapper;
import com.catcare.mapper.RescueExpenseMapper;
import com.catcare.mapper.RescueMedicalRecordMapper;
import com.catcare.mapper.RescueRecordMapper;
import com.catcare.mapper.RescueTaskMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    @Autowired
    private CatMapper catMapper;

    @Autowired
    private CatReportMapper catReportMapper;

    @Autowired
    private FeedingPointMapper feedingPointMapper;

    @Autowired
    private FeedingTaskMapper feedingTaskMapper;

    @Autowired
    private FeedingRecordMapper feedingRecordMapper;

    @Autowired
    private InventoryItemMapper inventoryItemMapper;

    @Autowired
    private RescueTaskMapper rescueTaskMapper;

    @Autowired
    private RescueRecordMapper rescueRecordMapper;

    @Autowired
    private RescueMedicalRecordMapper rescueMedicalRecordMapper;

    @Autowired
    private RescueExpenseMapper rescueExpenseMapper;

    @Autowired
    private AdoptionPostMapper adoptionPostMapper;

    @Autowired
    private AdoptionApplicationMapper adoptionApplicationMapper;

    @Autowired
    private AdoptionReviewMapper adoptionReviewMapper;

    @Cacheable(cacheNames = "dashboardCats", key = "'summary'")
    public DashboardCatsResponse cats() {
        DashboardCatsResponse resp = new DashboardCatsResponse();
        resp.setTotalCats(safeCount(catMapper.selectCount(new LambdaQueryWrapper<>())));
        resp.setNormalCats(safeCount(catMapper.selectCount(
            new LambdaQueryWrapper<Cat>().eq(Cat::getStatus, Cat.CatStatus.NORMAL))));
        resp.setRescuedCats(safeCount(catMapper.selectCount(
            new LambdaQueryWrapper<Cat>().eq(Cat::getStatus, Cat.CatStatus.RESCUED))));
        resp.setAdoptedCats(safeCount(catMapper.selectCount(
            new LambdaQueryWrapper<Cat>().eq(Cat::getStatus, Cat.CatStatus.ADOPTED))));
        resp.setPendingReports(safeCount(catReportMapper.selectCount(
            new LambdaQueryWrapper<CatReport>().eq(CatReport::getStatus, CatReport.ReportStatus.PENDING))));
        return resp;
    }

    @Cacheable(cacheNames = "dashboardFeeding", key = "'summary'")
    public DashboardFeedingResponse feeding() {
        DashboardFeedingResponse resp = new DashboardFeedingResponse();
        resp.setPointCount(safeCount(feedingPointMapper.selectCount(new LambdaQueryWrapper<>())));
        resp.setTaskPending(safeCount(feedingTaskMapper.selectCount(
            new LambdaQueryWrapper<FeedingTask>().eq(FeedingTask::getStatus, FeedingTask.TaskStatus.PENDING))));
        resp.setTaskClaimed(safeCount(feedingTaskMapper.selectCount(
            new LambdaQueryWrapper<FeedingTask>().eq(FeedingTask::getStatus, FeedingTask.TaskStatus.CLAIMED))));
        resp.setTaskCompleted(safeCount(feedingTaskMapper.selectCount(
            new LambdaQueryWrapper<FeedingTask>().eq(FeedingTask::getStatus, FeedingTask.TaskStatus.COMPLETED))));
        resp.setRecordCount(safeCount(feedingRecordMapper.selectCount(new LambdaQueryWrapper<>())));
        resp.setLowStockCount(safeCount(inventoryItemMapper.selectCount(
            new LambdaQueryWrapper<InventoryItem>()
                .apply("quantity <= warning_line"))));
        return resp;
    }

    @Cacheable(cacheNames = "dashboardRescue", key = "'summary'")
    public DashboardRescueResponse rescue() {
        DashboardRescueResponse resp = new DashboardRescueResponse();
        resp.setTaskPending(safeCount(rescueTaskMapper.selectCount(
            new LambdaQueryWrapper<RescueTask>().eq(RescueTask::getStatus, RescueTask.TaskStatus.PENDING))));
        resp.setTaskInProgress(safeCount(rescueTaskMapper.selectCount(
            new LambdaQueryWrapper<RescueTask>().eq(RescueTask::getStatus, RescueTask.TaskStatus.IN_PROGRESS))));
        resp.setTaskCompleted(safeCount(rescueTaskMapper.selectCount(
            new LambdaQueryWrapper<RescueTask>().eq(RescueTask::getStatus, RescueTask.TaskStatus.COMPLETED))));
        resp.setRescueRecordCount(safeCount(rescueRecordMapper.selectCount(new LambdaQueryWrapper<>())));
        resp.setMedicalRecordCount(safeCount(rescueMedicalRecordMapper.selectCount(new LambdaQueryWrapper<>())));
        resp.setTotalExpense(sumExpenseAmount());
        return resp;
    }

    @Cacheable(cacheNames = "dashboardAdoption", key = "'summary'")
    public DashboardAdoptionResponse adoption() {
        DashboardAdoptionResponse resp = new DashboardAdoptionResponse();
        resp.setPostPublished(safeCount(adoptionPostMapper.selectCount(
            new LambdaQueryWrapper<AdoptionPost>().eq(AdoptionPost::getStatus, AdoptionPost.PostStatus.PUBLISHED))));
        resp.setPostClosed(safeCount(adoptionPostMapper.selectCount(
            new LambdaQueryWrapper<AdoptionPost>().eq(AdoptionPost::getStatus, AdoptionPost.PostStatus.CLOSED))));
        resp.setApplicationPending(safeCount(adoptionApplicationMapper.selectCount(
            new LambdaQueryWrapper<AdoptionApplication>().eq(
                AdoptionApplication::getStatus, AdoptionApplication.ApplicationStatus.PENDING))));
        resp.setApplicationApproved(safeCount(adoptionApplicationMapper.selectCount(
            new LambdaQueryWrapper<AdoptionApplication>().eq(
                AdoptionApplication::getStatus, AdoptionApplication.ApplicationStatus.APPROVED))));
        resp.setApplicationRejected(safeCount(adoptionApplicationMapper.selectCount(
            new LambdaQueryWrapper<AdoptionApplication>().eq(
                AdoptionApplication::getStatus, AdoptionApplication.ApplicationStatus.REJECTED))));
        resp.setReviewCount(safeCount(adoptionReviewMapper.selectCount(new LambdaQueryWrapper<AdoptionReview>())));
        return resp;
    }

    private long safeCount(Long value) {
        return value == null ? 0L : value;
    }

    private BigDecimal sumExpenseAmount() {
        List<RescueExpense> expenses = rescueExpenseMapper.selectList(
            new LambdaQueryWrapper<RescueExpense>()
                .select(RescueExpense::getAmount)
        );
        BigDecimal total = BigDecimal.ZERO;
        for (RescueExpense expense : expenses) {
            if (expense.getAmount() != null) {
                total = total.add(expense.getAmount());
            }
        }
        return total;
    }
}
