package com.hongchen.smartwarehouse.controller;

import com.hongchen.smartwarehouse.common.Result;
import com.hongchen.smartwarehouse.dto.response.SystemStatusVO;
import com.hongchen.smartwarehouse.service.SystemService;
import com.hongchen.smartwarehouse.service.BackupService;
import java.io.IOException;
import javax.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * 系统管理控制器
 * 处理数据备份、恢复、系统状态检查等操作
 */
@RestController
@RequestMapping("/system")
public class SystemController {

    private final BackupService backupService;
    private final SystemService systemService;

    public SystemController(BackupService backupService, SystemService systemService) {
        this.backupService = backupService;
        this.systemService = systemService;
    }

    /**
     * 数据备份（导出）
     * 导出数据库数据为 SQL 文件，触发浏览器下载
     *
     * @param response HTTP 响应对象，用于设置文件流
     * @throws IOException 文件操作异常
     */
    @GetMapping("/backup")
    public void backupData(HttpServletResponse response) throws IOException {
        response.setContentType("application/octet-stream");
        response.setHeader("Content-Disposition", "attachment; filename=backup.sql");
        backupService.exportData(response.getOutputStream());
    }

    /**
     * 数据恢复（导入）
     * 导入 SQL 文件恢复数据库数据
     *
     * @param file 上传的 SQL 文件
     * @return 操作结果
     */
    @PostMapping("/restore")
    public Result<Void> restoreData(@RequestParam("file") MultipartFile file) {
        backupService.importData(file);
        return Result.success(null);
    }

    /**
     * 数据库状态检查
     * 检查数据库连接状态、类型、最后备份时间等信息
     *
     * @return 系统状态信息
     */
    @GetMapping("/status")
    public Result<SystemStatusVO> getSystemStatus() {
        SystemStatusVO status = systemService.getSystemStatus();
        return Result.success(status);
    }
}


