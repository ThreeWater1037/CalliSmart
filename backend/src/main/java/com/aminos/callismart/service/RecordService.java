package com.aminos.callismart.service;

import com.aminos.callismart.pojo.PageBean;
import com.aminos.callismart.pojo.Record;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public interface RecordService {
    //上传记录
    Record upload(Integer id ,Short font, String word, String exurl, Double score, String reurl);

    //查询记录
    List<Record> list(Integer id, Integer font, String word, LocalDateTime begin, LocalDateTime end);
}
