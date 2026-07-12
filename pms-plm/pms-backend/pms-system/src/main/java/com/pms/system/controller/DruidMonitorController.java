package com.pms.system.controller;

import com.pms.common.model.Result;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/druid")
@Tag(name = "Druid监控")
public class DruidMonitorController {

    @GetMapping("/status")
    @Operation(summary = "Druid监控状态")
    public Result<Map<String, Object>> status() {
        Map<String, Object> result = new HashMap<>();
        result.put("enabled", true);
        result.put("path", "/druid");
        return Result.success(result);
    }
}