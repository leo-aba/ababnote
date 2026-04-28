package edu.csust.ababnoteserver.mapper;

import edu.csust.ababnoteserver.entity.User;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface UserMapper {

    @Select("""
            select id,
                   user_name as userName,
                   user_password as userPassword
            from user
            where user_name = #{userName}
            limit 1
            """)
    User findByUserName(String userName);

    @Select("""
            select id,
                   user_name as userName,
                   user_password as userPassword
            from user
            where id = #{id}
            limit 1
            """)
    User findById(@Param("id") Integer id);

    @Update("update user set user_password = #{userPassword} where id = #{id}")
    void updatePasswordById(@Param("id") Integer id, @Param("userPassword") String userPassword);

    @org.apache.ibatis.annotations.Insert("insert into user(user_name, user_password) values(#{userName}, #{userPassword})")
    void insert(@Param("userName") String userName, @Param("userPassword") String userPassword);
}
