package com.shop.dto;

import lombok.Data;

@Data
public class PrinterConfigRequest {
    private String name;
    private String type;
    private String ipAddress;
    private Integer port;
    private String serialPort;
    private Integer baudRate;
    private String usbPath;
    private Integer paperWidth;
    private Integer linesPerPage;
    private Boolean autoCut;
    private Boolean openCashDrawer;
    private Boolean beepAfterPrint;
    private Boolean isDefault;
    private Boolean enabled;
}
