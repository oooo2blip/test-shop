package com.shop.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "printer_configs")
public class PrinterConfig {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @Column(nullable = false)
    private String name;
    
    @Column(nullable = false)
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
    
    @Column(nullable = false)
    private Boolean isDefault;
    
    @Column(nullable = false)
    private Boolean enabled;
    
    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        if (type == null) {
            type = "NETWORK";
        }
        if (port == null) {
            port = 9100;
        }
        if (baudRate == null) {
            baudRate = 9600;
        }
        if (paperWidth == null) {
            paperWidth = 80;
        }
        if (linesPerPage == null) {
            linesPerPage = 60;
        }
        if (autoCut == null) {
            autoCut = true;
        }
        if (openCashDrawer == null) {
            openCashDrawer = false;
        }
        if (beepAfterPrint == null) {
            beepAfterPrint = false;
        }
        if (isDefault == null) {
            isDefault = false;
        }
        if (enabled == null) {
            enabled = true;
        }
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
