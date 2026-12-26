package com.nchu.bookmarket.dto;

/**
 * 发布/编辑二手书的表单回填对象。
 * 所有字段使用 String，保证非法输入时也能原样保留并给出明确的中文提示。
 */
public class BookForm {
    private String title;
    private String categoryId;
    private String price;
    private String conditionLevel;
    private String description;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(String categoryId) {
        this.categoryId = categoryId;
    }

    public String getPrice() {
        return price;
    }

    public void setPrice(String price) {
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
}
