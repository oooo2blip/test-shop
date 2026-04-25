package com.shop.event;

import com.shop.entity.Order;
import com.shop.service.PrintService;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

@Component
public class OrderPrintListener {
    
    private final PrintService printService;
    
    public OrderPrintListener(PrintService printService) {
        this.printService = printService;
    }
    
    @Async
    @EventListener
    public void handleOrderCompletedEvent(OrderCompletedEvent event) {
        Order order = event.getOrder();
        
        try {
            System.out.println("订单完成，开始打印小票，订单号：" + order.getOrderNo());
            printService.printOrder(order.getId());
            System.out.println("小票打印完成，订单号：" + order.getOrderNo());
        } catch (Exception e) {
            System.err.println("小票打印失败：" + e.getMessage());
            e.printStackTrace();
        }
    }
}
