package com.sdcp.module.product.repository;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.sdcp.module.product.entity.Product;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {

    /**
     * 直接更新 data_status，绕过 @TableLogic 的自动 WHERE 条件
     */
    @Update("UPDATE t_product SET data_status = #{status} WHERE id = #{id}")
    int updateStatusById(@Param("id") Long id, @Param("status") Integer status);

    /**
     * 管理端查询：查询所有未删除的商品（data_status != 2），绕过 @TableLogic 的 data_status=0 限制
     * 支持可选的 status 筛选、keyword 模糊搜索、categoryId、regionId 过滤
     */
    @Select("<script>" +
            "SELECT * FROM t_product" +
            " WHERE data_status != 2" +
            "<if test='status != null'> AND data_status = #{status}</if>" +
            "<if test='keyword != null and keyword != \"\"'> AND (product_name LIKE CONCAT('%',#{keyword},'%') OR shop_name LIKE CONCAT('%',#{keyword},'%'))</if>" +
            "<if test='categoryId != null'> AND category_id = #{categoryId}</if>" +
            "<if test='regionId != null'> AND region_id = #{regionId}</if>" +
            " ORDER BY create_time DESC" +
            "</script>")
    Page<Product> selectAdminPage(Page<Product> page,
                                   @Param("status") Integer status,
                                   @Param("keyword") String keyword,
                                   @Param("categoryId") Long categoryId,
                                   @Param("regionId") Long regionId);
}
