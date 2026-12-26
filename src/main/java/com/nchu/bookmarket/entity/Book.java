package com.nchu.bookmarket.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Arrays;
import java.util.Collections;
import java.util.Date;
import java.util.List;

/**
 * 二手书 JavaBean，对应 book 表；categoryName、sellerNickname 来自列表关联查询。
 */
public class Book implements Serializable {
    private static final long serialVersionUID = 1L;

    public static final String STATUS_ON_SALE = "ON_SALE";
    public static final String STATUS_OFF_SHELF = "OFF_SHELF";
    public static final String STATUS_DELETED = "DELETED";
    public static final List<String> CONDITION_LEVELS = Collections.unmodifiableList(
            Arrays.asList("全新", "九成新", "八成新", "七成新", "有笔记"));

    private Long id;
    private String title;
    private Integer categoryId;
    private Long sellerId;
    private BigDecimal price;
    private String conditionLevel;
    private String description;
    private String coverPath;
    private String status;
    private Date createTime;

    /* 以下两个字段不存库，仅用于页面展示。 */
    private String categoryName;
    private String sellerNickname;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Integer getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Integer categoryId) {
        this.categoryId = categoryId;
    }

    public Long getSellerId() {
        return sellerId;
    }

    public void setSellerId(Long sellerId) {
        this.sellerId = sellerId;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public void setPrice(BigDecimal price) {
        this.price = price;
    }

    public String getConditionLevel() {
        return conditionLevel;
    }

    public void setConditionLevel(String conditionLevel) {
        this.conditionLevel = conditionLevel;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCoverPath() {
        return coverPath;
    }

    public void setCoverPath(String coverPath) {
        this.coverPath = coverPath;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreateTime() {
        return createTime;
    }

    public void setCreateTime(Date createTime) {
        this.createTime = createTime;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSellerNickname() {
        return sellerNickname;
    }

    public void setSellerNickname(String sellerNickname) {
        this.sellerNickname = sellerNickname;
    }

    /** 便于 JSP 以 ${book.statusLabel} 输出中文状态。 */
    public String getStatusLabel() {
        if (STATUS_ON_SALE.equals(status)) {
            return "在售";
        }
        if (STATUS_OFF_SHELF.equals(status)) {
            return "已下架";
        }
        if (STATUS_DELETED.equals(status)) {
            return "已删除";
        }
        return status == null ? "" : status;
    }
}
