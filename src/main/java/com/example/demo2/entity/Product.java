package com.example.demo2.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import com.baomidou.mybatisplus.extension.handlers.JacksonTypeHandler;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Map;

@Data
@TableName(value = "product", autoResultMap = true)
public class Product {
    private Long id;
    private String name;
    private String brand;
    private BigDecimal price;
    private Integer stock;
    private Integer status;
    private Integer categoryId;

    // 🚀 必须加上这一行，解决 getSales() 报错！
    private Integer sales;

    @TableField(typeHandler = JacksonTypeHandler.class)
    private Map<String, Object> attributes;
}