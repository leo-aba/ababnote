package edu.csust.ababnoteserver.mapper;

import edu.csust.ababnoteserver.entity.Note;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface NoteMapper {

    /**
     * 获取笔记
     *
     * @return String
     */
    @Select("select id, user_id, note from note where user_id = #{userId} order by id desc limit 1")
    Note getLatestByUserId(@Param("userId") Integer userId);

    /**
     * 修改笔记
     *
     * @param note
     */
    @Update("update note set note = #{note} where id = #{id}")
    void updateById(@Param("id") Integer id, @Param("note") String note);

    @Insert("insert into note(user_id, note) values(#{userId}, #{note})")
    void insert(@Param("userId") Integer userId, @Param("note") String note);
}
