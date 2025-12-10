package com.hongchen.smartwarehouse.dto.response;

import lombok.Data;

@Data
public class SystemStatusVO {

    private String dbStatus;
    private String lastBackupTime;
    private String dbType;
    private Boolean backupSupported;
}


