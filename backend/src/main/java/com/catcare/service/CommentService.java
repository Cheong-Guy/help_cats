package com.catcare.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.catcare.entity.Cat;
import com.catcare.entity.Comment;
import com.catcare.entity.Like;
import com.catcare.entity.User;
import com.catcare.mapper.CatMapper;
import com.catcare.mapper.CommentMapper;
import com.catcare.mapper.LikeMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class CommentService {

    @Autowired
    private CommentMapper commentMapper;

    @Autowired
    private CatMapper catMapper;

    @Autowired
    private LikeMapper likeMapper;

    public Comment addComment(Long catId, String content, Long parentId, User user) {
        Cat cat = catMapper.selectById(catId);
        if (cat == null) {
            throw new RuntimeException("Cat not found");
        }

        Comment comment = new Comment();
        comment.setCatId(catId);
        comment.setUserId(user.getId());
        comment.setContent(content);

        if (parentId != null) {
            Comment parent = commentMapper.selectById(parentId);
            if (parent == null) {
                throw new RuntimeException("Parent comment not found");
            }
            comment.setParentId(parentId);
        }

        commentMapper.insert(comment);
        return comment;
    }

    public Comment reply(Long parentId, String content, User user) {
        Comment parent = commentMapper.selectById(parentId);
        if (parent == null) {
            throw new RuntimeException("Parent comment not found");
        }

        Comment comment = new Comment();
        comment.setCatId(parent.getCatId());
        comment.setUserId(user.getId());
        comment.setContent(content);
        comment.setParentId(parentId);
        commentMapper.insert(comment);
        return comment;
    }

    public IPage<Comment> listByCat(Long catId, int page, int size) {
        Page<Comment> mpPage = new Page<>(page + 1L, size);
        LambdaQueryWrapper<Comment> wrapper = new LambdaQueryWrapper<Comment>()
            .eq(Comment::getCatId, catId)
            .orderByDesc(Comment::getCreatedAt);
        return commentMapper.selectPage(mpPage, wrapper);
    }

    public Comment like(Long commentId, User user) {
        Comment comment = getById(commentId);
        Long count = likeMapper.selectCount(
            new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, user.getId())
                .eq(Like::getCommentId, commentId)
        );
        if (count != null && count > 0) {
            return comment;
        }

        Like like = new Like();
        like.setUserId(user.getId());
        like.setCommentId(commentId);
        likeMapper.insert(like);

        comment.setLikeCount((comment.getLikeCount() == null ? 0 : comment.getLikeCount()) + 1);
        commentMapper.updateById(comment);
        return comment;
    }

    public Comment unlike(Long commentId, User user) {
        Comment comment = getById(commentId);

        Like like = likeMapper.selectOne(
            new LambdaQueryWrapper<Like>()
                .eq(Like::getUserId, user.getId())
                .eq(Like::getCommentId, commentId)
                .last("LIMIT 1")
        );
        if (like == null) {
            return comment;
        }

        likeMapper.deleteById(like.getId());
        int current = comment.getLikeCount() == null ? 0 : comment.getLikeCount();
        comment.setLikeCount(Math.max(0, current - 1));
        commentMapper.updateById(comment);
        return comment;
    }

    private Comment getById(Long commentId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null) {
            throw new RuntimeException("Comment not found");
        }
        return comment;
    }
}
