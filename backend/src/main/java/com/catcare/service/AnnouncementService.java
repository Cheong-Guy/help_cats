package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Announcement;
import com.catcare.entity.User;
import com.catcare.mapper.AnnouncementMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class AnnouncementService {

    @Autowired
    private AnnouncementMapper announcementMapper;

    public Announcement create(Announcement announcement, User author) {
        announcement.setAuthorId(author.getId());
        announcementMapper.insert(announcement);
        return announcement;
    }

    public Announcement update(Long id, Announcement data) {
        Announcement announcement = getById(id);
        announcement.setTitle(data.getTitle());
        announcement.setContent(data.getContent());
        announcement.setPinned(data.getPinned());
        announcementMapper.updateById(announcement);
        return announcement;
    }

    public void delete(Long id) {
        announcementMapper.deleteById(id);
    }

    public IPage<Announcement> list(int page, int size) {
        Page<Announcement> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<Announcement> wrapper = new LambdaQueryWrapper<Announcement>()
            .orderByDesc(Announcement::getPinned)
            .orderByDesc(Announcement::getCreatedAt);
        return announcementMapper.selectPage(mpPage, wrapper);
    }

    public Announcement getAndIncreaseViews(Long id) {
        Announcement announcement = getById(id);
        announcement.setViews((announcement.getViews() == null ? 0 : announcement.getViews()) + 1);
        announcementMapper.updateById(announcement);
        return announcement;
    }

    private Announcement getById(Long id) {
        Announcement announcement = announcementMapper.selectById(id);
        if (announcement == null) {
            throw new RuntimeException("Announcement not found");
        }
        return announcement;
    }
}
