package com.aminos.callismart.service.impl;

import com.aminos.callismart.mapper.RecordMapper;
import com.aminos.callismart.pojo.PageBean;
import com.aminos.callismart.pojo.Record;
import com.aminos.callismart.service.RecordService;
import com.github.pagehelper.Page;
import com.github.pagehelper.PageHelper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class RecordServiceImpl implements RecordService {
    //自动注入记录映射器
    @Autowired
    private RecordMapper recordMapper;

    //上传记录
    @Override
    public Record upload(Integer id, Short font, String word, String exurl, Double score, String reurl) {
        //插入新记录
        Record record;
        recordMapper.insert(id,font,word,exurl,score,reurl,LocalDateTime.now());
        //根据刚上传的评测图片查询记录
        record=recordMapper.select(exurl);

        return record;
    }

    //查询记录
    @Override
    public List<Record> list(Integer id, Integer font, String word, LocalDateTime begin, LocalDateTime end) {
        return recordMapper.list(id,font,word,begin,end);
    }
}
