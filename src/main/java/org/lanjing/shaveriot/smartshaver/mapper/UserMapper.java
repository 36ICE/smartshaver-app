package org.lanjing.shaveriot.smartshaver.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.lanjing.shaveriot.smartshaver.entity.User;

@Mapper
public interface UserMapper extends BaseMapper<User> {

    /** 根据 openid 查询用户 */
    User selectByOpenid(@Param("openid") String openid);

    /** 根据 openid 更新用户（name/avatar） */
    int updateByOpenid(User user);
}
