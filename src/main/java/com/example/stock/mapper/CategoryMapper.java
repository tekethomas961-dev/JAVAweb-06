package com.example.stock.mapper;

import com.example.stock.entity.Category;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface CategoryMapper {

    @Select("SELECT id, name, description FROM category ORDER BY id")
    List<Category> findAll();

    @Select("SELECT id, name, description FROM category WHERE id = #{id}")
    Category findById(@Param("id") Integer id);

    @Insert("INSERT INTO category(name, description) VALUES(#{name}, #{description})")
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(Category category);
}
