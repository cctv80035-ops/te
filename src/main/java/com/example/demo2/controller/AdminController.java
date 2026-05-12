package com.example.demo2.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo2.entity.Product;
import com.example.demo2.entity.User;
import com.example.demo2.mapper.ProductMapper;
import com.example.demo2.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/admin")
public class AdminController {
    @Autowired private com.example.demo2.mapper.ProductMapper productMapper;
    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    // 1. 基础数据统计 (销售、库存、用户、催办)
    @GetMapping("/stats")
    public Map<String, Object> getStats() {
        Map<String, Object> map = new HashMap<>();
        map.put("totalSales", jdbcTemplate.queryForObject("SELECT COALESCE(SUM(total_amount), 0) FROM orders", Double.class));
        map.put("userCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM user WHERE role = 0", Long.class));
        map.put("productCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM product", Long.class));
        map.put("urgeCount", jdbcTemplate.queryForObject("SELECT COUNT(*) FROM orders WHERE urge_status = 1 AND status = 0", Long.class));
        return map;
    }

    // 2. 商品管理：列表、新增/编辑、状态调整
    @GetMapping("/products")
    public List<com.example.demo2.entity.Product> list() { return productMapper.selectList(null); }

    @PostMapping("/products/save")
    public String save(@RequestBody com.example.demo2.entity.Product p) {
        if (p.getId() == null) { p.setSales(0); p.setStatus(1); productMapper.insert(p); }
        else { productMapper.updateById(p); }
        return "保存成功";
    }

    // 3. 订单处理：发货
    @GetMapping("/orders")
    public List<Map<String, Object>> orders() {
        return jdbcTemplate.queryForList("SELECT o.*, u.username FROM orders o JOIN user u ON o.user_id = u.id ORDER BY o.urge_status DESC, o.create_time DESC");
    }
    @PostMapping("/ship")
    public String ship(@RequestParam String sn) {
        jdbcTemplate.update("UPDATE orders SET status = 1, urge_status = 0 WHERE order_sn = ?", sn);
        return "已发货";
    }

    // 4. 用户管理：禁用/启用
    @GetMapping("/users")
    public List<Map<String, Object>> users() { return jdbcTemplate.queryForList("SELECT id, username, status FROM user WHERE role = 0"); }

    @PostMapping("/users/status")
    public String userStatus(@RequestParam Long id, @RequestParam Integer status) {
        jdbcTemplate.update("UPDATE user SET status = ? WHERE id = ?", status, id);
        return "操作成功";
    }
}