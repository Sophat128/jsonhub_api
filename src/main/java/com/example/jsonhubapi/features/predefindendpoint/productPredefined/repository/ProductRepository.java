package com.example.jsonhubapi.features.predefindendpoint.productPredefined.repository;

import com.example.jsonhubapi.features.predefindendpoint.model.JsonModel;
import org.apache.ibatis.annotations.*;
import org.springframework.stereotype.Repository;

import java.util.List;


@Repository
@Mapper
public interface ProductRepository {

    @Select("""
            select jsonb_array_elements(predefined_data)
            from predefined_endpoint
            where predefined_name = 'Product';
                        
                        
                        """)
    List<Object> getAllProducts();

    @Select("""
             SELECT jsonb_build_object('name', obj ->> 'name',
                                      'price', (obj ->> 'price')::float4,
                                      'category', (obj ->> 'category'),
                                      'description', (obj ->> 'description'),
                                      'currency', (obj ->> 'currency'),
                                      'manufacture', (obj ->> 'manufacture'),
                                      'stock', (obj ->> 'stock')::int) AS predefined_data
            FROM predefined_endpoint,
                 jsonb_array_elements(predefined_data) AS obj
            WHERE obj ->> 'id' = #{id}::text
            LIMIT 1;
            """)
    @Result(column = "predefined_data", property = "data")
    JsonModel getProductById(@Param("id") Long id);

    @Select("""
            
            """)
    String postProductPredefine(String myJson);
}