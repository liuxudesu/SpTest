package com.sky.service.impl;

import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import com.sky.constant.MessageConstant;
import com.sky.constant.StatusConstant;
import com.sky.dto.SetmealDTO;
import com.sky.dto.SetmealPageQueryDTO;
import com.sky.entity.Setmeal;
import com.sky.entity.SetmealDish;
import com.sky.exception.DeletionNotAllowedException;
import com.sky.mapper.DishMapper;
import com.sky.mapper.SetmealDishMapper;
import com.sky.mapper.SetmealMapper;
import com.sky.result.PageResult;
import com.sky.service.SetmealService;
import com.sky.vo.DishItemVO;
import com.sky.vo.SetmealVO;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Service
@Transactional
public class SetmealServiceImpl implements SetmealService {
    @Autowired
    private SetmealMapper setmealMapper;
    @Autowired
    private SetmealDishMapper setmealDishMapper;
    @Autowired
    private DishMapper dishMapper;

    /**
     * 根据分类id查询套餐
     * @param categoryId
     * @return
     */
    @Override
    public List<Setmeal> queryByCategoryId(String categoryId) {
        return setmealMapper.queryByCategoryId(categoryId);
    }

    /**
     * 根据套餐id查询包含的菜品
     * @param id
     * @return
     */
    @Override
    public List<DishItemVO> queryById(String id) {
        List<DishItemVO> dishItemVOS = setmealMapper.queryById(id);
        return  dishItemVOS;
    }

    /**
     * 分页查询
     * @param setmealPageQueryDTO
     * @return
     */
    @Override
    public PageResult pageQuery(SetmealPageQueryDTO setmealPageQueryDTO) {
        PageHelper.startPage(setmealPageQueryDTO.getPage(),setmealPageQueryDTO.getPageSize());
        Page<Setmeal> page = setmealMapper.pageQuery(setmealPageQueryDTO);
        return new PageResult(page.getTotal(),page.getResult());
    }

    /**
     * 根据id查询套餐
     * @param id
     * @return
     */
    @Override
    public SetmealVO getById(Long id) {
        SetmealVO setmealVO = new SetmealVO();
        Setmeal setmeal = setmealMapper.querySetMealById(id);
        BeanUtils.copyProperties(setmeal,setmealVO);
        List<SetmealDish> dishes = setmealDishMapper.getSetmealDishBySetmealId(id);
        setmealVO.getSetmealDishes().addAll(dishes);
        return setmealVO;
    }

    /**
     * 新增套餐
     * @param setmealDTO
     */
    @Override
    public void addSetmeal(SetmealDTO setmealDTO) {
        Setmeal setmeal = new Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        List<SetmealDish> dishes1 = setmealDTO.getSetmealDishes();
        setmealMapper.addSetmeal(setmeal);
        Long setmealId = setmeal.getId();
        List<SetmealDish> dishes2 = new ArrayList<>();
        for (SetmealDish setmealDish : dishes1) {
            setmealDish.setSetmealId(setmealId);
            dishes2.add(setmealDish);
        }
        setmealDishMapper.insertBatch(dishes2);

    }

    /**
     * 套餐起售、停售
     * @param status
     * @param id
     */
    @Override
    public void startOrStop(Integer status, Long id) {
        Setmeal  setmeal = new Setmeal();
        setmeal.setStatus(status);
        setmeal.setId(id);
        setmealMapper.update(setmeal);
    }

    /**
     * 批量删除套餐
     * @param ids
     */
    @Override
    @Transactional
    public void deleteBatch(List<Long> ids) {
        //先判断要删除的套餐是否为起售中
        for (Long id : ids) {
            Setmeal setmeal = setmealMapper.querySetMealById(id);
            if(setmeal.getStatus()== StatusConstant.ENABLE){
                //如果起售中,抛出业务异常
                throw new DeletionNotAllowedException(MessageConstant.SETMEAL_ON_SALE);
            }
        }

        for (Long id : ids) {
            //然后批量删除套餐和套餐菜品信息
            setmealMapper.deleteById(id);
            setmealDishMapper.deleteBySetmealId(id);
        }
    }

    /**
     * 修改套餐
     * @param setmealDTO
     */
    @Transactional
    @Override
    public void editSetmeal(SetmealDTO setmealDTO) {
        Long setmealId = setmealDTO.getId();
        List<SetmealDish> dishes = setmealDTO.getSetmealDishes();
        Setmeal setmeal = new  Setmeal();
        BeanUtils.copyProperties(setmealDTO,setmeal);
        //修改套餐
        setmealMapper.update(setmeal);
        //删除原先套餐菜品
        setmealDishMapper.deleteBySetmealId(setmealId);
        //新增套餐菜品

        if (dishes != null && dishes.size() > 0) {
            for (SetmealDish dish : dishes) {
                dish.setSetmealId(setmealId);
            }
            setmealDishMapper.insertBatch(dishes);
        }
    }


}
