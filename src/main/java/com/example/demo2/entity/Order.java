package com.example.demo2.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders") // 对应数据库里的 orders 表
public class Order {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Long productId; // 对应你之前在数据库加的字段
    private BigDecimal totalAmount;
    private Integer status; // 0:待支付, 1:待发货...
    private String address;
    private LocalDateTime createTime;
}