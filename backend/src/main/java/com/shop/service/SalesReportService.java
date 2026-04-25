package com.shop.service;

import com.shop.entity.Order;
import com.shop.entity.OrderItem;
import com.shop.entity.OrderStatus;
import com.shop.repository.OrderRepository;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.temporal.TemporalAdjusters;
import java.util.*;

@Service
public class SalesReportService {
    
    private final OrderRepository orderRepository;
    
    public SalesReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }
    
    public Map<String, Object> getSalesStatsByPeriod(String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start;
        LocalDateTime end = now;
        
        switch (period.toLowerCase()) {
            case "week":
                start = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).with(LocalTime.MIN);
                break;
            case "month":
                start = now.with(TemporalAdjusters.firstDayOfMonth()).with(LocalTime.MIN);
                end = now.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
                break;
            case "day":
            default:
                start = now.with(LocalTime.MIN);
                end = now.with(LocalTime.MAX);
                break;
        }
        
        List<Order> orders = orderRepository.findByStatusAndCreatedAtBetween(
                OrderStatus.PAID, start, end
        );
        
        BigDecimal totalSales = BigDecimal.ZERO;
        int orderCount = 0;
        Map<Long, Integer> productSales = new HashMap<>();
        
        for (Order order : orders) {
            totalSales = totalSales.add(order.getActualPaid());
            orderCount++;
            
            for (OrderItem item : order.getItems()) {
                productSales.merge(item.getProduct().getId(), item.getQuantity(), Integer::sum);
            }
        }
        
        BigDecimal avgOrderValue = orderCount > 0 
                ? totalSales.divide(BigDecimal.valueOf(orderCount), 2, BigDecimal.ROUND_HALF_UP)
                : BigDecimal.ZERO;
        
        Map<String, Object> stats = new HashMap<>();
        stats.put("period", period);
        stats.put("startDate", start.toLocalDate());
        stats.put("endDate", end.toLocalDate());
        stats.put("totalSales", totalSales);
        stats.put("orderCount", orderCount);
        stats.put("avgOrderValue", avgOrderValue);
        
        return stats;
    }
    
    public List<Map<String, Object>> getTopProducts(int limit) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        List<Order> orders = orderRepository.findByStatusAndCreatedAtBetween(
                OrderStatus.PAID, thirtyDaysAgo, LocalDateTime.now()
        );
        
        Map<Long, Map<String, Object>> productStats = new HashMap<>();
        
        for (Order order : orders) {
            for (OrderItem item : order.getItems()) {
                Long productId = item.getProduct().getId();
                productStats.computeIfAbsent(productId, k -> {
                    Map<String, Object> stats = new HashMap<>();
                    stats.put("productId", productId);
                    stats.put("productName", item.getProduct().getName());
                    stats.put("quantity", 0);
                    stats.put("revenue", BigDecimal.ZERO);
                    return stats;
                });
                
                Map<String, Object> stats = productStats.get(productId);
                stats.put("quantity", (int) stats.get("quantity") + item.getQuantity());
                stats.put("revenue", ((BigDecimal) stats.get("revenue")).add(item.getTotalPrice()));
            }
        }
        
        List<Map<String, Object>> topProducts = new ArrayList<>(productStats.values());
        topProducts.sort((a, b) -> ((Integer) b.get("quantity")).compareTo((Integer) a.get("quantity")));
        
        return topProducts.size() > limit ? topProducts.subList(0, limit) : topProducts;
    }
    
    public Map<String, Object> getTrendData(String period) {
        LocalDateTime now = LocalDateTime.now();
        Map<String, Object> trend = new LinkedHashMap<>();
        List<String> labels = new ArrayList<>();
        List<BigDecimal> salesData = new ArrayList<>();
        List<Integer> orderData = new ArrayList<>();
        
        switch (period.toLowerCase()) {
            case "week":
                for (int i = 6; i >= 0; i--) {
                    LocalDate date = now.minusDays(i).toLocalDate();
                    LocalDateTime start = date.atStartOfDay();
                    LocalDateTime end = date.atTime(LocalTime.MAX);
                    
                    labels.add(date.getDayOfMonth() + "日");
                    addDailyData(labels, salesData, orderData, start, end, i == 0);
                }
                break;
            case "month":
                LocalDate firstDay = now.with(TemporalAdjusters.firstDayOfMonth()).toLocalDate();
                int daysInMonth = now.toLocalDate().lengthOfMonth();
                for (int i = 0; i < daysInMonth; i++) {
                    LocalDate date = firstDay.plusDays(i);
                    if (date.isAfter(now.toLocalDate())) break;
                    
                    LocalDateTime start = date.atStartOfDay();
                    LocalDateTime end = date.atTime(LocalTime.MAX);
                    
                    labels.add((i + 1) + "日");
                    addDailyData(labels, salesData, orderData, start, end, false);
                }
                break;
            case "day":
            default:
                int currentHour = now.getHour();
                for (int i = 0; i <= currentHour; i++) {
                    LocalDateTime start = now.withHour(i).withMinute(0).withSecond(0).withNano(0);
                    LocalDateTime end = start.withHour(i).withMinute(59).withSecond(59);
                    
                    labels.add(i + "时");
                    addDailyData(labels, salesData, orderData, start, end, false);
                }
                break;
        }
        
        trend.put("labels", labels);
        trend.put("sales", salesData);
        trend.put("orders", orderData);
        
        return trend;
    }
    
    private void addDailyData(List<String> labels, List<BigDecimal> salesData, 
                              List<Integer> orderData, LocalDateTime start, LocalDateTime end, boolean isToday) {
        List<Order> orders = orderRepository.findByStatusAndCreatedAtBetween(
                OrderStatus.PAID, start, end
        );
        
        BigDecimal dailySales = BigDecimal.ZERO;
        for (Order order : orders) {
            dailySales = dailySales.add(order.getActualPaid());
        }
        
        salesData.add(dailySales);
        orderData.add(orders.size());
    }
    
    public List<Order> getOrdersForExport(String period) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime start;
        LocalDateTime end = now;
        
        switch (period.toLowerCase()) {
            case "week":
                start = now.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).with(LocalTime.MIN);
                break;
            case "month":
                start = now.with(TemporalAdjusters.firstDayOfMonth()).with(LocalTime.MIN);
                end = now.with(TemporalAdjusters.lastDayOfMonth()).with(LocalTime.MAX);
                break;
            case "day":
            default:
                start = now.with(LocalTime.MIN);
                end = now.with(LocalTime.MAX);
                break;
        }
        
        return orderRepository.findByStatusAndCreatedAtBetween(OrderStatus.PAID, start, end);
    }
}
