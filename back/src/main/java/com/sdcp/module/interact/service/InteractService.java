package com.sdcp.module.interact.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.common.util.SecurityUtil;
import com.sdcp.module.interact.dto.InteractListDTO;
import com.sdcp.module.interact.dto.InteractSubmitDTO;
import com.sdcp.module.interact.entity.InteractThread;
import com.sdcp.module.interact.repository.InteractThreadMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class InteractService {

    private final InteractThreadMapper interactMapper;

    public PageResult<InteractListDTO> list(int pageNum, int pageSize, String keyword) {
        Page<InteractThread> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InteractThread> wrapper = new LambdaQueryWrapper<InteractThread>()
                .eq(InteractThread::getDataStatus, 0);
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(InteractThread::getTitle, keyword).or().like(InteractThread::getContent, keyword));
        }
        wrapper.orderByDesc(InteractThread::getCreateTime);
        Page<InteractThread> result = interactMapper.selectPage(page, wrapper);
        List<InteractListDTO> records = result.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PageResult<InteractListDTO> listForAdmin(int pageNum, int pageSize, String keyword, Boolean hasReply) {
        Page<InteractThread> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<InteractThread> wrapper = new LambdaQueryWrapper<InteractThread>()
                .eq(InteractThread::getDataStatus, 0);
        if (StringUtils.hasText(keyword)) {
            wrapper.like(InteractThread::getTitle, keyword);
        }
        if (hasReply != null) {
            if (hasReply) {
                wrapper.isNotNull(InteractThread::getReplyContent);
            } else {
                wrapper.isNull(InteractThread::getReplyContent);
            }
        }
        wrapper.orderByDesc(InteractThread::getCreateTime);
        Page<InteractThread> result = interactMapper.selectPage(page, wrapper);
        List<InteractListDTO> records = result.getRecords().stream().map(this::toDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public InteractListDTO submit(InteractSubmitDTO submitDTO) {
        InteractThread thread = new InteractThread();
        thread.setTitle(submitDTO.getTitle());
        thread.setContent(submitDTO.getContent());
        thread.setAuthorId(SecurityUtil.getCurrentUserId());
        thread.setAuthorName(SecurityUtil.getCurrentUsername());
        interactMapper.insert(thread);
        return toDTO(thread);
    }

    public InteractListDTO getDetail(Long id) {
        InteractThread thread = interactMapper.selectById(id);
        if (thread == null || thread.getDataStatus() == 2) return null;
        return toDTO(thread);
    }

    public InteractListDTO reply(Long id, String replyContent) {
        InteractThread thread = interactMapper.selectById(id);
        if (thread == null) return null;
        LocalDateTime now = LocalDateTime.now();
        interactMapper.update(null, new LambdaUpdateWrapper<InteractThread>()
                .eq(InteractThread::getId, id)
                .set(InteractThread::getReplyContent, replyContent)
                .set(InteractThread::getReplyBy, "管理员")
                .set(InteractThread::getReplyTime, now));
        thread.setReplyContent(replyContent);
        thread.setReplyBy("管理员");
        thread.setReplyTime(now);
        return toDTO(thread);
    }

    public void delete(Long id) {
        interactMapper.deleteById(id);
    }

    private InteractListDTO toDTO(InteractThread t) {
        InteractListDTO dto = new InteractListDTO();
        dto.setId(t.getId());
        dto.setTitle(t.getTitle());
        dto.setContent(t.getContent());
        dto.setAuthorName(t.getAuthorName());
        dto.setCreateTime(t.getCreateTime());
        dto.setReplyContent(t.getReplyContent());
        dto.setReplyBy(t.getReplyBy());
        dto.setReplyTime(t.getReplyTime());
        return dto;
    }
}
