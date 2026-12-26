package com.nchu.bookmarket.service.impl;

import com.nchu.bookmarket.entity.Category;
import com.nchu.bookmarket.mapper.CategoryMapper;
import com.nchu.bookmarket.service.CategoryService;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    public CategoryServiceImpl(CategoryMapper categoryMapper) {
        this.categoryMapper = categoryMapper;
    }

    @Override
    public List<Category> listEnabled() {
        return categoryMapper.listEnabled();
    }

    @Override
    public Category getEnabledById(Integer id) {
        return id == null ? null : categoryMapper.findEnabledById(id);
    }
}
