package com.sdcp.module.partner.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.common.result.PageResult;
import com.sdcp.common.util.SecurityUtil;
import com.sdcp.module.partner.dto.*;
import com.sdcp.module.partner.entity.EcoPartner;
import com.sdcp.module.partner.repository.EcoPartnerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class PartnerService {

    private final EcoPartnerMapper partnerMapper;

    public PageResult<PartnerListDTO> listForPortal(int pageNum, int pageSize, String partnerType, String keyword) {
        Page<EcoPartner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EcoPartner> wrapper = new LambdaQueryWrapper<EcoPartner>()
                .eq(EcoPartner::getAuditStatus, 2)
                .eq(EcoPartner::getIsDisplay, 1)
                .eq(EcoPartner::getDataStatus, 0);
        if (StringUtils.hasText(partnerType)) wrapper.eq(EcoPartner::getPartnerType, partnerType);
        if (StringUtils.hasText(keyword)) wrapper.like(EcoPartner::getUnitName, keyword);
        wrapper.orderByDesc(EcoPartner::getWeightLevel).orderByDesc(EcoPartner::getCreateTime);
        Page<EcoPartner> result = partnerMapper.selectPage(page, wrapper);
        List<PartnerListDTO> records = result.getRecords().stream().map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PageResult<PartnerListDTO> listForAdmin(int pageNum, int pageSize, String keyword, Integer auditStatus, String partnerType) {
        Page<EcoPartner> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<EcoPartner> wrapper = new LambdaQueryWrapper<EcoPartner>()
                .eq(EcoPartner::getDataStatus, 0);
        if (StringUtils.hasText(keyword)) wrapper.like(EcoPartner::getUnitName, keyword);
        if (auditStatus != null) wrapper.eq(EcoPartner::getAuditStatus, auditStatus);
        if (StringUtils.hasText(partnerType)) wrapper.eq(EcoPartner::getPartnerType, partnerType);
        wrapper.orderByDesc(EcoPartner::getCreateTime);
        Page<EcoPartner> result = partnerMapper.selectPage(page, wrapper);
        List<PartnerListDTO> records = result.getRecords().stream().map(this::toListDTO).collect(Collectors.toList());
        return PageResult.of(records, result.getTotal(), (int) result.getCurrent(), (int) result.getSize());
    }

    public PartnerDetailDTO getDetail(Long id) {
        EcoPartner p = partnerMapper.selectById(id);
        if (p == null || p.getDataStatus() == 2) return null;
        PartnerDetailDTO dto = new PartnerDetailDTO();
        dto.setId(p.getId());
        dto.setUnitName(p.getUnitName());
        dto.setUniformCode(p.getUniformCode());
        dto.setPartnerType(p.getPartnerType());
        dto.setUnitNature(p.getUnitNature());
        dto.setIndustryType(p.getIndustryType());
        dto.setContactName(p.getContactName());
        dto.setContactPhone(p.getContactPhone());
        dto.setEmail(p.getEmail());
        dto.setOfficialWebsiteLink(p.getOfficialWebsiteLink());
        dto.setSynopsis(p.getSynopsis());
        dto.setStarRating(p.getStarRating());
        dto.setAuditStatus(p.getAuditStatus());
        dto.setAuditRemark(p.getAuditRemark());
        dto.setLogoUrl(p.getFileId2() != null ? "/api/file/download/" + p.getFileId2() : null);
        dto.setCreateTime(p.getCreateTime());
        return dto;
    }

    public void apply(PartnerApplyDTO applyDTO) {
        EcoPartner partner = new EcoPartner();
        partner.setUnitName(applyDTO.getUnitName());
        partner.setUniformCode(applyDTO.getUniformCode());
        partner.setPartnerType(applyDTO.getPartnerType());
        partner.setUnitNature(applyDTO.getUnitNature());
        partner.setIndustryType(applyDTO.getIndustryType());
        partner.setContactName(applyDTO.getContactName());
        partner.setContactPhone(applyDTO.getContactPhone());
        partner.setEmail(applyDTO.getEmail());
        partner.setOfficialWebsiteLink(applyDTO.getOfficialWebsiteLink());
        partner.setSynopsis(applyDTO.getSynopsis());
        partner.setFileId1(applyDTO.getFileId1());
        partner.setFileId2(applyDTO.getFileId2());
        partner.setFileId5(applyDTO.getFileId5());
        partner.setAuditStatus(0);
        partner.setUserId(SecurityUtil.getCurrentUserId());
        partnerMapper.insert(partner);
    }

    public void audit(Long id, PartnerAuditDTO auditDTO) {
        EcoPartner partner = partnerMapper.selectById(id);
        if (partner != null) {
            partner.setAuditStatus(auditDTO.getAuditStatus());
            partner.setAuditRemark(auditDTO.getAuditRemark());
            partnerMapper.updateById(partner);
        }
    }

    public void delete(Long id) {
        partnerMapper.deleteById(id);
    }

    private PartnerListDTO toListDTO(EcoPartner p) {
        PartnerListDTO dto = new PartnerListDTO();
        dto.setId(p.getId());
        dto.setUnitName(p.getUnitName());
        dto.setPartnerType(p.getPartnerType());
        dto.setIndustryType(p.getIndustryType());
        dto.setAuditStatus(p.getAuditStatus());
        dto.setContactName(p.getContactName());
        dto.setContactPhone(p.getContactPhone());
        dto.setLogoUrl(p.getFileId2() != null ? "/api/file/download/" + p.getFileId2() : null);
        return dto;
    }
}
