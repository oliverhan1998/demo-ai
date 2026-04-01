package com.sdcp.module.system.controller;

import com.sdcp.common.result.R;
import com.sdcp.module.interact.repository.InteractThreadMapper;
import com.sdcp.module.partner.repository.EcoPartnerMapper;
import com.sdcp.module.product.repository.ProductMapper;
import com.sdcp.module.statistics.dto.StatisticsDTO;
import com.sdcp.module.statistics.entity.ComputingStatistics;
import com.sdcp.module.statistics.repository.ComputingStatisticsMapper;
import com.sdcp.module.system.dto.DashboardOverviewDTO;
import com.sdcp.module.user.repository.SysUserMapper;
import com.sdcp.security.RequireAdmin;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

@Api(tags = "管理端-仪表盘")
@RestController
@RequestMapping("/api/admin/dashboard")
@RequireAdmin
@RequiredArgsConstructor
public class AdminDashboardController {

    private final SysUserMapper userMapper;
    private final ProductMapper productMapper;
    private final InteractThreadMapper interactMapper;
    private final EcoPartnerMapper partnerMapper;
    private final ComputingStatisticsMapper statisticsMapper;

    @ApiOperation("概览数据")
    @GetMapping("/overview")
    public R<DashboardOverviewDTO> overview() {
        DashboardOverviewDTO dto = new DashboardOverviewDTO();
        dto.setUserCount(userMapper.selectCount(new LambdaQueryWrapper<>()));
        dto.setProductCount(productMapper.selectCount(new LambdaQueryWrapper<>()));
        dto.setPendingInteractCount(interactMapper.selectCount(
                new LambdaQueryWrapper<com.sdcp.module.interact.entity.InteractThread>()
                        .isNull(com.sdcp.module.interact.entity.InteractThread::getReplyContent)
                        .eq(com.sdcp.module.interact.entity.InteractThread::getDataStatus, 0)));
        dto.setPendingPartnerCount(partnerMapper.selectCount(
                new LambdaQueryWrapper<com.sdcp.module.partner.entity.EcoPartner>()
                        .eq(com.sdcp.module.partner.entity.EcoPartner::getAuditStatus, 0)
                        .eq(com.sdcp.module.partner.entity.EcoPartner::getDataStatus, 0)));
        return R.ok(dto);
    }

    @ApiOperation("获取统计数据")
    @GetMapping("/statistics")
    public R<List<StatisticsDTO>> getStatistics() {
        List<ComputingStatistics> stats = statisticsMapper.selectList(
                new LambdaQueryWrapper<ComputingStatistics>().orderByAsc(ComputingStatistics::getSortOrder));
        return R.ok(stats.stream().map(s -> {
            StatisticsDTO dto = new StatisticsDTO();
            dto.setId(s.getId());
            dto.setStatKey(s.getStatKey());
            dto.setStatValue(s.getStatValue());
            dto.setStatUnit(s.getStatUnit());
            dto.setStatLabel(s.getStatLabel());
            dto.setSortOrder(s.getSortOrder());
            return dto;
        }).collect(Collectors.toList()));
    }

    @ApiOperation("更新统计数据")
    @PutMapping("/statistics")
    public R<Void> updateStatistics(@RequestBody List<StatisticsDTO> statsList) {
        for (StatisticsDTO dto : statsList) {
            ComputingStatistics stat = statisticsMapper.selectById(dto.getId());
            if (stat != null) {
                stat.setStatValue(dto.getStatValue());
                stat.setStatUnit(dto.getStatUnit());
                stat.setStatLabel(dto.getStatLabel());
                stat.setSortOrder(dto.getSortOrder());
                statisticsMapper.updateById(stat);
            }
        }
        return R.ok();
    }
}
