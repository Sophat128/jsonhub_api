package com.example.jsonhubapi.features.predefindendpoint.productPredefined.repository;

import com.example.jsonhubapi.features.predefindendpoint.productPredefined.model.JsonModel;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
@Mapper
public interface GoodsRepository {

    @Select("""
            select * from predefined_endpoint where predefined_name = 'Product';
                        
                        """)
    @Results(
            id = "jsonMapping", value = {
            @Result(column = "predefined_data", property = "data"),
    })
    List<JsonModel> getAllGoods();

    @Select("SELECT * FROM product  WHERE id = #{id}")
    @ResultMap("jsonMapping")
    JsonModel getGoodById(@Param("id") Long id);


}