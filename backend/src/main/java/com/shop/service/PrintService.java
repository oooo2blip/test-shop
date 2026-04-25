package com.shop.service;

import com.shop.entity.*;
import com.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.io.*;
import java.net.Socket;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PrintService {
    
    private final OrderRepository orderRepository;
    private final ReceiptTemplateService receiptTemplateService;
    private final PrinterConfigService printerConfigService;
    
    public PrintService(OrderRepository orderRepository,
                       ReceiptTemplateService receiptTemplateService,
                       PrinterConfigService printerConfigService) {
        this.orderRepository = orderRepository;
        this.receiptTemplateService = receiptTemplateService;
        this.printerConfigService = printerConfigService;
    }
    
    public String generateReceiptContent(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        ReceiptTemplate template;
        try {
            template = receiptTemplateService.getDefaultTemplate();
        } catch (Exception e) {
            template = createDefaultTemplate();
        }
        
        return buildReceiptContent(order, template);
    }
    
    public String generateReceiptContent(Long orderId, Long templateId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        
        ReceiptTemplate template = receiptTemplateService.getTemplateById(templateId);
        
        return buildReceiptContent(order, template);
    }
    
    public void printOrder(Long orderId) {
        printOrder(orderId, null, null);
    }
    
    public void printOrder(Long orderId, Long templateId, Long printerConfigId) {
        String content = templateId != null ? 
            generateReceiptContent(orderId, templateId) : 
            generateReceiptContent(orderId);
        
        PrinterConfig config;
        if (printerConfigId != null) {
            config = printerConfigService.getConfigById(printerConfigId);
        } else {
            try {
                config = printerConfigService.getDefaultConfig();
            } catch (Exception e) {
                System.out.println("=== 打印内容（无打印机配置） ===");
                System.out.println(content);
                System.out.println("=== 打印结束 ===");
                return;
            }
        }
        
        sendToPrinter(config, content);
    }
    
    private String buildReceiptContent(Order order, ReceiptTemplate template) {
        StringBuilder receipt = new StringBuilder();
        
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        int paperWidth = 32;
        
        if (template.getShopName() != null && !template.getShopName().isEmpty()) {
            receipt.append(centerText(template.getShopName(), paperWidth)).append("\n");
        }
        
        if (template.getShopAddress() != null && !template.getShopAddress().isEmpty()) {
            receipt.append(wrapText(template.getShopAddress(), paperWidth)).append("\n");
        }
        
        if (template.getShopPhone() != null && !template.getShopPhone().isEmpty()) {
            receipt.append(centerText("电话：" + template.getShopPhone(), paperWidth)).append("\n");
        }
        
        if (template.getHeader() != null && !template.getHeader().isEmpty()) {
            receipt.append(wrapText(template.getHeader(), paperWidth)).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        
        if (template.getShowOrderNo() != null && template.getShowOrderNo()) {
            receipt.append("订单号：").append(order.getOrderNo()).append("\n");
        }
        
        if (template.getShowDateTime() != null && template.getShowDateTime()) {
            receipt.append("时间：").append(order.getCreatedAt().format(dateFormatter)).append("\n");
        }
        
        if (template.getShowCashier() != null && template.getShowCashier() && order.getUser() != null) {
            receipt.append("收银员：").append(order.getUser().getRealName() != null ? 
                    order.getUser().getRealName() : order.getUser().getUsername()).append("\n");
        }
        
        if (template.getShowMember() != null && template.getShowMember() && order.getMember() != null) {
            receipt.append("会员：").append(order.getMember().getName()).append("(").append(order.getMember().getPhone()).append(")\n");
        }
        
        receipt.append("--------------------------------\n");
        receipt.append("商品名称        数量  单价  金额\n");
        receipt.append("--------------------------------\n");
        
        for (OrderItem item : order.getItems()) {
            String name = item.getProduct().getName();
            if (name.length() > 12) {
                name = name.substring(0, 12);
            }
            
            String line = String.format("%-12s %4d %6s %6s",
                    name,
                    item.getQuantity(),
                    item.getUnitPrice().setScale(2).toString(),
                    item.getTotalPrice().setScale(2).toString());
            receipt.append(line).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        
        receipt.append(String.format("%-18s %14s", "商品总计：", 
                "¥" + order.getTotalAmount().setScale(2).toString())).append("\n");
        
        if (template.getShowDiscount() != null && template.getShowDiscount() && 
            order.getDiscountAmount() != null && 
            order.getDiscountAmount().compareTo(BigDecimal.ZERO) > 0) {
            receipt.append(String.format("%-18s %14s", "优惠金额：", 
                    "-¥" + order.getDiscountAmount().setScale(2).toString())).append("\n");
        }
        
        if (template.getShowPoints() != null && template.getShowPoints() && order.getMember() != null) {
            int earnedPoints = order.getActualPaid().intValue();
            if (earnedPoints > 0) {
                receipt.append(String.format("%-18s %14s", "获得积分：", 
                        "+" + earnedPoints)).append("\n");
            }
        }
        
        receipt.append("--------------------------------\n");
        receipt.append(String.format("%-18s %14s", "应付金额：", 
                "¥" + order.getPayableAmount().setScale(2).toString())).append("\n");
        receipt.append(String.format("%-18s %14s", "实付金额：", 
                "¥" + order.getActualPaid().setScale(2).toString())).append("\n");
        receipt.append(String.format("%-18s %14s", "支付方式：", 
                getPaymentMethodText(order.getPaymentMethod()))).append("\n");
        
        if (order.getRemark() != null && !order.getRemark().isEmpty()) {
            receipt.append("--------------------------------\n");
            receipt.append("备注：").append(order.getRemark()).append("\n");
        }
        
        receipt.append("--------------------------------\n");
        
        if (template.getFooter() != null && !template.getFooter().isEmpty()) {
            receipt.append(wrapText(template.getFooter(), paperWidth)).append("\n");
        }
        
        receipt.append(centerText("谢谢惠顾，欢迎下次光临！", paperWidth)).append("\n");
        receipt.append("\n\n\n");
        
        return receipt.toString();
    }
    
    private String getPaymentMethodText(String paymentMethod) {
        if (paymentMethod == null) return "未知";
        switch (paymentMethod.toUpperCase()) {
            case "CASH": return "现金";
            case "WECHAT": return "微信支付";
            case "ALIPAY": return "支付宝";
            case "CARD": return "银行卡";
            case "MEMBER": return "会员余额";
            default: return paymentMethod;
        }
    }
    
    private String centerText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        int textLength = text.length();
        if (textLength >= width) {
            return text.substring(0, width);
        }
        
        int leftPadding = (width - textLength) / 2;
        int rightPadding = width - textLength - leftPadding;
        
        return " ".repeat(leftPadding) + text + " ".repeat(rightPadding);
    }
    
    private String wrapText(String text, int width) {
        if (text == null || text.isEmpty()) {
            return "";
        }
        
        StringBuilder result = new StringBuilder();
        int start = 0;
        while (start < text.length()) {
            int end = Math.min(start + width, text.length());
            if (result.length() > 0) {
                result.append("\n");
            }
            result.append(text, start, end);
            start = end;
        }
        return result.toString();
    }
    
    private ReceiptTemplate createDefaultTemplate() {
        ReceiptTemplate template = new ReceiptTemplate();
        template.setName("默认模板");
        template.setType("SALES");
        template.setShopName("商店管理系统");
        template.setShowDateTime(true);
        template.setShowOrderNo(true);
        template.setShowCashier(true);
        template.setShowMember(true);
        template.setShowDiscount(true);
        template.setShowPoints(true);
        template.setIsDefault(true);
        template.setEnabled(true);
        return template;
    }
    
    public List<String> getAvailablePrinters() {
        List<String> printers = new ArrayList<>();
        
        List<PrinterConfig> configs = printerConfigService.getAllConfigs();
        for (PrinterConfig config : configs) {
            printers.add(config.getName() + " (" + getTypeText(config.getType()) + ")");
        }
        
        return printers;
    }
    
    private String getTypeText(String type) {
        if ("NETWORK".equals(type)) return "网络";
        if ("SERIAL".equals(type)) return "串口";
        if ("USB".equals(type)) return "USB";
        return type;
    }
    
    public void testPrint(Long printerConfigId) {
        PrinterConfig config;
        if (printerConfigId != null) {
            config = printerConfigService.getConfigById(printerConfigId);
        } else {
            config = printerConfigService.getDefaultConfig();
        }
        
        String testContent = generateTestReceipt(config);
        
        sendToPrinter(config, testContent);
    }
    
    private String generateTestReceipt(PrinterConfig config) {
        StringBuilder receipt = new StringBuilder();
        int paperWidth = 32;
        
        receipt.append(centerText("测试打印", paperWidth)).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append("打印机名称：").append(config.getName()).append("\n");
        receipt.append("打印机类型：").append(getTypeText(config.getType())).append("\n");
        receipt.append("纸张宽度：").append(config.getPaperWidth()).append("mm\n");
        receipt.append("--------------------------------\n");
        
        receipt.append("商品名称        数量  单价  金额\n");
        receipt.append("--------------------------------\n");
        receipt.append("示例商品A        2  10.00  20.00\n");
        receipt.append("示例商品B        1  15.50  15.50\n");
        receipt.append("--------------------------------\n");
        receipt.append(String.format("%-18s %14s", "总计：", "¥35.50")).append("\n");
        receipt.append("--------------------------------\n");
        receipt.append(centerText("测试打印成功！", paperWidth)).append("\n");
        receipt.append("\n\n\n");
        
        return receipt.toString();
    }
    
    private void sendToPrinter(PrinterConfig config, String content) {
        System.out.println("=== 打印内容 ===");
        System.out.println(content);
        System.out.println("=== 打印结束 ===");
        System.out.println("打印机配置：" + config.getName());
        System.out.println("打印机类型：" + config.getType());
        
        try {
            if ("NETWORK".equals(config.getType())) {
                sendToNetworkPrinter(config, content);
            } else if ("SERIAL".equals(config.getType())) {
                sendToSerialPrinter(config, content);
            } else if ("USB".equals(config.getType())) {
                sendToUsbPrinter(config, content);
            } else {
                System.out.println("未知打印机类型，仅在控制台输出");
            }
        } catch (Exception e) {
            System.err.println("打印失败：" + e.getMessage());
            e.printStackTrace();
            throw new RuntimeException("打印失败：" + e.getMessage());
        }
    }
    
    private void sendToNetworkPrinter(PrinterConfig config, String content) throws IOException {
        String ipAddress = config.getIpAddress();
        int port = config.getPort() != null ? config.getPort() : 9100;
        
        System.out.println("网络打印：" + ipAddress + ":" + port);
        
        if (ipAddress == null || ipAddress.isEmpty()) {
            throw new RuntimeException("打印机IP地址未配置");
        }
        
        try (Socket socket = new Socket(ipAddress, port);
             OutputStream outputStream = socket.getOutputStream();
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(outputStream, StandardCharsets.UTF_8))) {
            
            byte[] initCmd = {0x1B, 0x40};
            outputStream.write(initCmd);
            
            writer.print(content);
            writer.flush();
            
            if (config.getAutoCut() != null && config.getAutoCut()) {
                byte[] cutCmd = {0x1D, 0x56, 0x41, 0x00};
                outputStream.write(cutCmd);
            }
            
            if (config.getOpenCashDrawer() != null && config.getOpenCashDrawer()) {
                byte[] drawerCmd = {0x1B, 0x70, 0x00, 0x19, (byte)0xFA};
                outputStream.write(drawerCmd);
            }
            
            outputStream.flush();
        }
        
        System.out.println("网络打印发送成功");
    }
    
    private void sendToSerialPrinter(PrinterConfig config, String content) {
        String serialPort = config.getSerialPort();
        int baudRate = config.getBaudRate() != null ? config.getBaudRate() : 9600;
        
        System.out.println("串口打印：" + serialPort + "，波特率：" + baudRate);
        
        if (serialPort == null || serialPort.isEmpty()) {
            throw new RuntimeException("串口未配置");
        }
        
        System.out.println("注意：串口打印需要额外的串口通信库（如RXTX或jSerialComm）");
        System.out.println("当前仅在控制台输出，请根据实际情况集成串口库");
    }
    
    private void sendToUsbPrinter(PrinterConfig config, String content) throws IOException {
        String usbPath = config.getUsbPath();
        
        System.out.println("USB打印：" + usbPath);
        
        if (usbPath == null || usbPath.isEmpty()) {
            throw new RuntimeException("USB路径未配置");
        }
        
        File printerFile = new File(usbPath);
        if (!printerFile.exists()) {
            System.out.println("警告：打印机设备 " + usbPath + " 不存在，仅在控制台输出");
            return;
        }
        
        try (FileOutputStream fos = new FileOutputStream(printerFile);
             PrintWriter writer = new PrintWriter(new OutputStreamWriter(fos, StandardCharsets.UTF_8))) {
            
            fos.write(new byte[]{0x1B, 0x40});
            
            writer.print(content);
            writer.flush();
            
            if (config.getAutoCut() != null && config.getAutoCut()) {
                fos.write(new byte[]{0x1D, 0x56, 0x41, 0x00});
            }
            
            if (config.getOpenCashDrawer() != null && config.getOpenCashDrawer()) {
                fos.write(new byte[]{0x1B, 0x70, 0x00, 0x19, (byte)0xFA});
            }
            
            fos.flush();
        }
        
        System.out.println("USB打印发送成功");
    }
}
