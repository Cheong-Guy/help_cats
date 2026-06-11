package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Cat;
import com.catcare.entity.RescueRecord;
import com.catcare.entity.User;
import com.catcare.mapper.CatMapper;
import com.catcare.mapper.RescueRecordMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional
public class RescueRecordService {

    @Autowired
    private RescueRecordMapper rescueRecordMapper;

    @Autowired
    private CatMapper catMapper;

    public RescueRecord createRescueRecord(Long catId, RescueRecord record, User user) {
        Cat cat = catMapper.selectById(catId);
        if (cat == null) {
            throw new RuntimeException("Cat not found");
        }
        record.setCatId(catId);
        record.setUserId(user.getId());
        rescueRecordMapper.insert(record);
        return record;
    }

    public IPage<RescueRecord> getUserRecords(Long userId, int page, int size) {
        Page<RescueRecord> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueRecord> wrapper = new LambdaQueryWrapper<RescueRecord>()
            .eq(RescueRecord::getUserId, userId)
            .orderByDesc(RescueRecord::getCreatedAt);
        return rescueRecordMapper.selectPage(mpPage, wrapper);
    }

    public IPage<RescueRecord> getCatRecords(Long catId, int page, int size) {
        Page<RescueRecord> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueRecord> wrapper = new LambdaQueryWrapper<RescueRecord>()
            .eq(RescueRecord::getCatId, catId)
            .orderByDesc(RescueRecord::getCreatedAt);
        return rescueRecordMapper.selectPage(mpPage, wrapper);
    }

    public IPage<RescueRecord> getUserRecordsByType(Long userId, RescueRecord.RecordType type, int page, int size) {
        Page<RescueRecord> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<RescueRecord> wrapper = new LambdaQueryWrapper<RescueRecord>()
            .eq(RescueRecord::getUserId, userId)
            .eq(RescueRecord::getType, type)
            .orderByDesc(RescueRecord::getCreatedAt);
        return rescueRecordMapper.selectPage(mpPage, wrapper);
    }

    public List<RescueRecord> getUserRecordsByDateRange(Long userId, LocalDateTime startDate, LocalDateTime endDate) {
        LambdaQueryWrapper<RescueRecord> wrapper = new LambdaQueryWrapper<RescueRecord>()
            .eq(RescueRecord::getUserId, userId)
            .between(RescueRecord::getCreatedAt, startDate, endDate)
            .orderByDesc(RescueRecord::getCreatedAt);
        return rescueRecordMapper.selectList(wrapper);
    }

    public RescueRecord getRecordById(Long id) {
        RescueRecord record = rescueRecordMapper.selectById(id);
        if (record == null) {
            throw new RuntimeException("Rescue record not found");
        }
        return record;
    }

    public void deleteRecord(Long id) {
        rescueRecordMapper.deleteById(id);
    }

    public List<RescueRecord> getRecordsByCatId(Long catId) {
        return rescueRecordMapper.selectList(
            new LambdaQueryWrapper<RescueRecord>()
                .eq(RescueRecord::getCatId, catId)
                .orderByDesc(RescueRecord::getCreatedAt)
        );
    }
}
