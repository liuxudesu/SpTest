package com.sky.service;

import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.UserNotLoginException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.utils.HttpClientUtil;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class UserServiceImpl implements  UserService {
    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;

    private static final String WX_URL = "https://api.weixin.qq.com/sns/jscode2session";

    /**
     * 登录
     * @param userLoginDTO
     * @return
     */
    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        Map<String,String > map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("grant_type","authorization_code");
        map.put("js_code",userLoginDTO.getCode());

        //向微信发送参数,获取openId
        String json = HttpClientUtil.doGet(WX_URL,map);
        //进行格式转化
        JSONObject jsonObject = JSONObject.parseObject(json);
        log.info("json:{}",json);

        String openId = jsonObject.getString("openid");
        //判断此openId在数据库中是否存在
        if (openId == null || openId.equals("")) {
            throw new UserNotLoginException(MessageConstant.LOGIN_FAILED);
        }
        User user = userMapper.selectUserInfoByOpenId(openId);
        if (user == null) {
            //代表没有注册过
            user = User.builder().openid(openId).createTime(LocalDateTime.now()).build();
            //注册用户
            userMapper.insert(user);
        }
        return user;
    }
}
