package com.example.stock.mapper;

import com.example.stock.dto.OutboundStatistics;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Result;
import org.apache.ibatis.annotations.Results;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface ReportMapper {

    @Select({
            "<script>",
            "SELECT",
            "  p.name AS product_name,",
            "  COALESCE(SUM(r.quantity), 0) AS total_out_quantity,",
            "  COUNT(r.id) AS out_count,",
            "  MAX(r.out_time) AS last_out_time",
            "FROM outbound_record r",
            "JOIN product p ON r.product_id = p.id",
            "JOIN category c ON p.category_id = c.id",
            "<where>",
            "  <if test=\"categoryName != null and categoryName != ''\">",
            "    AND c.name LIKE CONCAT('%', #{categoryName}, '%')",
            "  </if>",
            "  <if test=\"productName != null and productName != ''\">",
            "    AND p.name LIKE CONCAT('%', #{productName}, '%')",
            "  </if>",
            "  <if test=\"startTime != null and startTime != ''\">",
            "    AND r.out_time &gt;= #{startTime}",
            "  </if>",
            "  <if test=\"endTime != null and endTime != ''\">",
            "    AND r.out_time &lt;= #{endTime}",
            "  </if>",
            "  <if test=\"operator != null and operator != ''\">",
            "    AND r.operator LIKE CONCAT('%', #{operator}, '%')",
            "  </if>",
            "</where>",
            "GROUP BY p.id, p.name",
            "ORDER BY total_out_quantity DESC, last_out_time DESC",
            "</script>"
    })
    @Results({
            @Result(column = "product_name", property = "productName"),
            @Result(column = "total_out_quantity", property = "totalOutQuantity"),
            @Result(column = "out_count", property = "outCount"),
            @Result(column = "last_out_time", property = "lastOutTime")
    })
    List<OutboundStatistics> findOutboundStatistics(@Param("categoryName") String categoryName,
                                                    @Param("productName") String productName,
                                                    @Param("startTime") String startTime,
                                                    @Param("endTime") String endTime,
                                                    @Param("operator") String operator);
}
