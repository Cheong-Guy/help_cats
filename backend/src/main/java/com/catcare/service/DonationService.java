package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Donation;
import com.catcare.entity.User;
import com.catcare.mapper.DonationMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class DonationService {

    @Autowired
    private DonationMapper donationMapper;

    public Donation createDonation(Donation donation, User user) {
        donation.setUserId(user.getId());
        donationMapper.insert(donation);
        return donation;
    }

    public IPage<Donation> getUserDonations(Long userId, int page, int size) {
        Page<Donation> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<Donation>()
            .eq(Donation::getUserId, userId)
            .orderByDesc(Donation::getCreatedAt);
        return donationMapper.selectPage(mpPage, wrapper);
    }

    public IPage<Donation> getDonationsByStatus(Donation.DonationStatus status, int page, int size) {
        Page<Donation> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<Donation>()
            .eq(Donation::getStatus, status)
            .orderByDesc(Donation::getCreatedAt);
        return donationMapper.selectPage(mpPage, wrapper);
    }

    public IPage<Donation> getAll(int page, int size) {
        Page<Donation> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<Donation> wrapper = new LambdaQueryWrapper<Donation>()
            .orderByDesc(Donation::getCreatedAt);
        return donationMapper.selectPage(mpPage, wrapper);
    }

    public Donation updateStatus(Long donationId, Donation.DonationStatus status) {
        Donation donation = donationMapper.selectById(donationId);
        if (donation == null) {
            throw new RuntimeException("Donation not found");
        }
        donation.setStatus(status);
        donationMapper.updateById(donation);
        return donation;
    }
}
