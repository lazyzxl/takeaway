package com.sky.service.impl;

import com.alibaba.fastjson.JSONObject;
import com.sky.constant.MessageConstant;
import com.sky.dto.UserLoginDTO;
import com.sky.entity.User;
import com.sky.exception.LoginFailedException;
import com.sky.mapper.UserMapper;
import com.sky.properties.WeChatProperties;
import com.sky.service.UserService;
import com.sky.utils.HttpClientUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
public class userServiceImpl implements UserService {
    public static final String  wx="http://wechat.qq.com";
    @Autowired
    private WeChatProperties weChatProperties;
    @Autowired
    private UserMapper userMapper;
    @Override
    public User wxLogin(UserLoginDTO userLoginDTO) {
        Map<String,Object> map = new HashMap<>();
        map.put("appid",weChatProperties.getAppid());
        map.put("secret",weChatProperties.getSecret());
        map.put("code",userLoginDTO.getCode());
        map.put("grant_type","authorization_code");
        String respone = HttpClientUtil.doGet(wx, map);
        JSONObject jsonObject = JSONObject.parseObject(respone);
        String openId = jsonObject.getString("open_id");
        if(openId==null){
            throw new LoginFailedException(MessageConstant.LOGIN_FAILED);
        }
        User user = userMapper.getUserByOpenId(openId);
        if(user==null){
             user = User.builder()
                    .openid(openId)
                    .createTime(LocalDateTime.now())
                    .build();
             userMapper.insert(user);
        }
        return user;
    }
}
