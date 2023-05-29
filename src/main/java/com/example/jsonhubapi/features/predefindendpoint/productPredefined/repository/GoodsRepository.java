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

    @Select("""
             SELECT jsonb_build_object('name', obj ->> 'name',
                                      'price', (obj ->> 'price')::float4,
                                      'category', (obj ->> 'category'),
                                      'description', (obj ->> 'description'),
                                      'currency', (obj ->> 'currency'),
                                      'manufacture', (obj ->> 'manufacture'),
                                      'stock', (obj ->> 'stock')::int) AS selected_object
            FROM predefined_endpoint,
                 jsonb_array_elements(predefined_data) AS obj
            WHERE obj ->> 'id' = '#{id}'
            LIMIT 1;
            """)
    @ResultMap("jsonMapping")
    JsonModel getGoodById(@Param("id") Long id);


}