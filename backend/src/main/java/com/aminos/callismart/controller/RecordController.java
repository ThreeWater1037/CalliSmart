package com.aminos.callismart.controller;

import com.aminos.callismart.pojo.PageBean;
import com.aminos.callismart.pojo.Record;
import com.aminos.callismart.pojo.Result;
import com.aminos.callismart.service.RecordService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;


//查看历史记录模块控制器
@Slf4j
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class RecordController {
//自动注入记录服务
    @Autowired
    private RecordService recordService;
    //根据用户id查看历史记录
    @GetMapping("/list/{id}")
    public Result list(@PathVariable Integer id,
                       Integer font,
                       String word,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime begin,
                       @DateTimeFormat(pattern = "yyyy-MM-dd") LocalDateTime end){
        //获得记录列表
        List<Record> recordList=recordService.list(id,font,word,begin,end);
        return Result.success(recordList);

    }

}
