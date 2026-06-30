package com.aminos.callismart.mapper;

import com.aminos.callismart.pojo.Record;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.time.LocalDateTime;
import java.util.List;

@Mapper
public interface RecordMapper {

    //查询记录
    public List<Record> list(Integer id, Integer font, String word, LocalDateTime begin, LocalDateTime end);

    //上传记录
    @Insert("insert into practicerecord(userid,font, word, eximage, reimage, loadtime, score) "
    +"values (#{id},#{font},#{word},#{exurl},#{reurl},#{now},#{score})")
    void insert(Integer id, Short font, String word, String exurl, Double score, String reurl, LocalDateTime now);

    //获得记录
    @Select("select * from practicerecord where eximage=#{exurl}")
    Record select(String exurl);
}
