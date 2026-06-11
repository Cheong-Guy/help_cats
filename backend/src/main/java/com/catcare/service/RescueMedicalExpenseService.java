package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.RescueExpense;
import com.catcare.entity.RescueMedicalRecord;
import com.catcare.entity.User;
import com.catcare.mapper.RescueExpenseMapper;
import com.catcare.mapper.RescueMedicalRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@Transactional
public class RescueMedicalExpenseService {

    @Autowired
    private RescueMedicalRecordMapper rescueMedicalRecordMapper;

    @Autowired
    private RescueExpenseMapper rescueExpenseMapper;

    public IPage<RescueMedicalRecord> listMedicalRecords(Long catId, int page, int size) {
        Page<RescueMedicalRecord> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueMedicalRecord> wrapper = new LambdaQueryWrapper<RescueMedicalRecord>()
            .orderByDesc(RescueMedicalRecord::getRecordTime)
            .orderByDesc(RescueMedicalRecord::getCreatedAt);
        if (catId != null) {
            wrapper.eq(RescueMedicalRecord::getCatId, catId);
        }
        return rescueMedicalRecordMapper.selectPage(mpPage, wrapper);
    }

    @CacheEvict(cacheNames = {"dashboardRescue"}, allEntries = true)
    public RescueMedicalRecord createMedicalRecord(RescueMedicalRecord record, User user) {
        record.setCreatedBy(user.getId());
        if (record.getRecordTime() == null) {
            record.setRecordTime(LocalDateTime.now());
        }
        rescueMedicalRecordMapper.insert(record);
        return record;
    }

    public IPage<RescueExpense> listExpenses(Long catId, int page, int size) {
        Page<RescueExpense> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueExpense> wrapper = new LambdaQueryWrapper<RescueExpense>()
            .orderByDesc(RescueExpense::getPayTime)
            .orderByDesc(RescueExpense::getCreatedAt);
        if (catId != null) {
            wrapper.eq(RescueExpense::getCatId, catId);
        }
        return rescueExpenseMapper.selectPage(mpPage, wrapper);
    }

    @CacheEvict(cacheNames = {"dashboardRescue"}, allEntries = true)
    public RescueExpense createExpense(RescueExpense expense, User user) {
        expense.setCreatedBy(user.getId());
        if (expense.getPayTime() == null) {
            expense.setPayTime(LocalDateTime.now());
        }
        rescueExpenseMapper.insert(expense);
        return expense;
    }
}

