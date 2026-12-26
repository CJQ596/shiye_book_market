package com.nchu.bookmarket.entity;

import java.io.Serializable;

/**
 * 二手书分类 JavaBean，对应 category 表。
 */
public class Category implements Serializable {
    private static final long serialVersionUID = 1L;

    private Integer id;
    private String name;
    /** 1 启用 / 0 停用：发布时只允许选择启用的分类。 */
    private Integer enabled;

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Integer getEnabled() {
        return enabled;
    }

    public void setEnabled(Integer enabled) {
        this.enabled = enabled;
    }
}
