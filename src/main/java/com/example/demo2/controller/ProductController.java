package com.example.demo2.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.demo2.entity.Product;
import com.example.demo2.mapper.ProductMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
public class ProductController {

    @Autowired
    private ProductMapper productMapper;

    /**
     * 1. 综合筛选接口（支持品牌、分类、价格多条件）
     */
    @GetMapping("/search")
    public List<Product> search(
            @RequestParam(required = false) String brand,
            @RequestParam(required = false) Integer categoryId,
            @RequestParam(required = false) Double minPrice,
            @RequestParam(required = false) Double maxPrice) {

        LambdaQueryWrapper<Product> wrapper = new LambdaQueryWrapper<>();

        // 核心：只展示已上架商品
        wrapper.eq(Product::getStatus, 1);

        // 条件1：品牌模糊匹配
        if (StringUtils.hasText(brand)) {
            wrapper.like(Product::getBrand, brand);
        }
        // 条件2：多级分类精准匹配
        if (categoryId != null) {
            wrapper.eq(Product::getCategoryId, categoryId);
        }
        // 条件3：价格区间过滤
        if (minPrice != null) wrapper.ge(Product::getPrice, minPrice);
        if (maxPrice != null) wrapper.le(Product::getPrice, maxPrice);

        // 默认按销量排序展示
        wrapper.orderByDesc(Product::getSales);

        return productMapper.selectList(wrapper);
    }

    /**
     * 2. 热门推荐接口（对应首页顶部推荐位）
     */
    @GetMapping("/hot")
    public List<Product> getHotProducts() {
        return productMapper.selectList(new LambdaQueryWrapper<Product>()
                .eq(Product::getStatus, 1)
                .orderByDesc(Product::getSales) // 销量最高的排前面
                .last("LIMIT 3")); // 仅抽取前三名作为“镇店之宝”
    }
}