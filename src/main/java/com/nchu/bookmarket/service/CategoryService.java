package com.nchu.bookmarket.service;

import com.nchu.bookmarket.entity.Category;

import java.util.List;

public interface CategoryService {
    List<Category> listEnabled();

    Category getEnabledById(Integer id);
}
