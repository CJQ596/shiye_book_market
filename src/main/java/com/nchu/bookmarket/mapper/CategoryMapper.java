package com.nchu.bookmarket.mapper;

import com.nchu.bookmarket.entity.Category;
import org.apache.ibatis.annotations.Param;

import java.util.List;

public interface CategoryMapper {
    List<Category> listEnabled();

    Category findEnabledById(@Param("id") Integer id);
}
