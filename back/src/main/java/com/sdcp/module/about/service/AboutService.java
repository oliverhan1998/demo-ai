package com.sdcp.module.about.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdcp.module.about.dto.AboutContentDTO;
import com.sdcp.module.about.entity.AboutContent;
import com.sdcp.module.about.repository.AboutContentMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AboutService {

    private final AboutContentMapper aboutMapper;

    public AboutContentDTO getContent() {
        List<AboutContent> list = aboutMapper.selectList(
                new LambdaQueryWrapper<AboutContent>()
                        .eq(AboutContent::getDataStatus, 0)
                        .last("LIMIT 1"));
        if (list.isEmpty()) return null;
        AboutContent about = list.get(0);
        AboutContentDTO dto = new AboutContentDTO();
        dto.setId(about.getId());
        dto.setContent(about.getContent());
        return dto;
    }

    public void updateContent(String content) {
        List<AboutContent> list = aboutMapper.selectList(
                new LambdaQueryWrapper<AboutContent>()
                        .eq(AboutContent::getDataStatus, 0)
                        .last("LIMIT 1"));
        if (list.isEmpty()) {
            AboutContent about = new AboutContent();
            about.setContent(content);
            aboutMapper.insert(about);
        } else {
            AboutContent about = list.get(0);
            about.setContent(content);
            aboutMapper.updateById(about);
        }
    }
}
