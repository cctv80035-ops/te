package com.example.demo2.controller;

import com.example.demo2.entity.Product;
import com.example.demo2.entity.User;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {
    @Autowired private org.springframework.jdbc.core.JdbcTemplate jdbcTemplate;

    // 1. 保留核心结算逻辑 (含库存拦截、地址、支付方式、销量累加)
    @PostMapping("/create")
    @org.springframework.transaction.annotation.Transactional(rollbackFor = Exception.class)
    public String createOrder(@RequestBody Map<String, Object> params, HttpSession session) {
        com.example.demo2.entity.User user = (com.example.demo2.entity.User) session.getAttribute("user");
        if (user == null) return "LOGIN_REQUIRED";

        List<Map> items = (List<Map>) params.get("items");
        String sn = UUID.randomUUID().toString().replace("-","").substring(0,12);

        // 插入订单 (保留地址和支付)
        jdbcTemplate.update("INSERT INTO orders(order_sn, user_id, total_amount, address_info, pay_type, status, urge_status) VALUES(?,?,?,?,?,?,0)",
                sn, user.getId(), params.get("total"), params.get("address"), params.get("payType"), 0);

        for (Map item : items) {
            // 核心：扣库存(防超卖) + 累加销量(热门推荐基础)
            int r = jdbcTemplate.update("UPDATE product SET stock = stock - 1, sales = sales + 1 WHERE id = ? AND stock >= 1", item.get("id"));
            if (r == 0) throw new RuntimeException("商品 [" + item.get("name") + "] 已售罄");
        }
        return "结算成功，单号：" + sn;
    }

    // 2. 新增：用户催发货逻辑
    @PostMapping("/urge")
    public String urgeOrder(@RequestParam String sn) {
        jdbcTemplate.update("UPDATE orders SET urge_status = 1 WHERE order_sn = ?", sn);
        return "已收到催促，管理员将优先处理您的订单！";
    }

    // 3. 保留：查询我的订单
    @GetMapping("/my")
    public List<Map<String, Object>> getMy(HttpSession session) {
        com.example.demo2.entity.User user = (com.example.demo2.entity.User) session.getAttribute("user");
        if (user == null) return new ArrayList<>();
        return jdbcTemplate.queryForList("SELECT * FROM orders WHERE user_id=? ORDER BY create_time DESC", user.getId());
    }
}