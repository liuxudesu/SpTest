package com.sky.mapper;

import com.sky.entity.User;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Options;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface UserMapper {
    /**
     * 通过当前openId查询用户信息
     * @param openId
     * @return
     */
    @Select("select * from user where openid = #{openId}")
    User selectUserInfoByOpenId(String openId);

    /**
     * 注册新用户
     * @param user
     */
    @Options(useGeneratedKeys = true, keyProperty = "id")
    @Insert("insert into user(openid, name, phone, sex, id_number, avatar, create_time) " +
            "values (#{openid},#{name},#{phone},#{sex},#{idNumber},#{avatar},#{createTime})")
    void insert(User user);

    /**
     * 查询今日注册用户
     * @return
     */
    @Select("select count(*) from user where create_time >= #{begin} ")
    Integer selectNewUsers(LocalDateTime begin);
}
