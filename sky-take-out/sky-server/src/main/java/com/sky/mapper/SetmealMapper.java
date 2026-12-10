package com.sky.mapper;

import com.sky.entity.Setmeal;
import com.sky.vo.DishItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface SetmealMapper {

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Select("select * from setmeal where category_id = #{categoryId} and status = 1")
    List<Setmeal> queryByCategoryId(String categoryId);

    /**
     * 根据套餐id查询套餐
     * @param id
     * @return
     */
    @Select("select d.name, sd.copies, d.image, d.description from setmeal_dish sd " +
            "join dish d on sd.dish_id = d.id " +
            "where sd.setmeal_id = #{setmealId} and d.status = 1")
    List<DishItemVO> queryById(String id);
}
