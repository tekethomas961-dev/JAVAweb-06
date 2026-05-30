package com.example.stock.mapper;

import com.example.stock.entity.OutboundRecord;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.One;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.mapping.FetchType;

import java.util.List;

@Mapper
public interface OutboundRecordMapper {

    @Insert("""
            INSERT INTO outbound_record(product_id, quantity, out_time, operator)
            VALUES(#{productId}, #{quantity}, #{outTime}, #{operator})
            """)
    @Options(useGeneratedKeys = true, keyProperty = "id")
    int insert(OutboundRecord outboundRecord);

    @Select("""
            SELECT id, product_id, quantity, out_time, operator
            FROM outbound_record
            WHERE product_id = #{productId}
            ORDER BY out_time DESC, id DESC
            """)
    @Results(id = "outboundBaseMap", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "out_time", property = "outTime"),
            @Result(column = "operator", property = "operator")
    })
    List<OutboundRecord> findByProductId(@Param("productId") Integer productId);

    @Select({
            "<script>",
            "SELECT id, product_id, quantity, out_time, operator",
            "FROM outbound_record",
            "<where>",
            "  <if test=\"startTime != null and startTime != ''\">",
            "    AND out_time &gt;= #{startTime}",
            "  </if>",
            "  <if test=\"endTime != null and endTime != ''\">",
            "    AND out_time &lt;= #{endTime}",
            "  </if>",
            "  <if test=\"productId != null\">",
            "    AND product_id = #{productId}",
            "  </if>",
            "</where>",
            "ORDER BY out_time DESC, id DESC",
            "</script>"
    })
    @Results(id = "outboundProductMap", value = {
            @Result(id = true, column = "id", property = "id"),
            @Result(column = "product_id", property = "productId"),
            @Result(column = "quantity", property = "quantity"),
            @Result(column = "out_time", property = "outTime"),
            @Result(column = "operator", property = "operator"),
            @Result(column = "product_id", property = "product",
                    one = @One(select = "com.example.stock.mapper.ProductMapper.findProductWithCategoryById", fetchType = FetchType.EAGER))
    })
    List<OutboundRecord> findRecordsByTimeRange(@Param("startTime") String startTime,
                                                @Param("endTime") String endTime,
                                                @Param("productId") Integer productId);
}
