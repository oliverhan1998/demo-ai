package com.sdcp.module.system.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.sdcp.common.result.R;
import com.sdcp.module.system.entity.SysConfig;
import com.sdcp.module.system.repository.SysConfigMapper;
import com.sdcp.security.RequireAdmin;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Api(tags = "管理端-系统配置")
@RestController
@RequestMapping("/api/admin/system")
@RequireAdmin
@RequiredArgsConstructor
public class AdminSystemController {

    private final SysConfigMapper configMapper;

    @ApiOperation("获取配置")
    @GetMapping("/config")
    public R<Map<String, String>> getConfig() {
        List<SysConfig> configs = configMapper.selectList(new LambdaQueryWrapper<>());
        Map<String, String> map = new LinkedHashMap<>();
        for (SysConfig c : configs) {
            map.put(c.getConfigKey(), c.getConfigValue());
        }
        return R.ok(map);
    }

    @ApiOperation("更新配置")
    @PutMapping("/config")
    public R<Void> updateConfig(@RequestBody Map<String, String> configMap) {
        for (Map.Entry<String, String> entry : configMap.entrySet()) {
            SysConfig config = configMapper.selectOne(
                    new LambdaQueryWrapper<SysConfig>().eq(SysConfig::getConfigKey, entry.getKey()));
            if (config != null) {
                config.setConfigValue(entry.getValue());
                configMapper.updateById(config);
            } else {
                config = new SysConfig();
                config.setConfigKey(entry.getKey());
                config.setConfigValue(entry.getValue());
                configMapper.insert(config);
            }
        }
        return R.ok();
    }
}
