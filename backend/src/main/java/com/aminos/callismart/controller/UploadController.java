package com.aminos.callismart.controller;


import com.aminos.callismart.algorithm.AlgorithmClient;
import com.aminos.callismart.algorithm.AlgorithmException;
import com.aminos.callismart.algorithm.AlgorithmResult;
import com.aminos.callismart.pojo.Record;
import com.aminos.callismart.pojo.Result;
import com.aminos.callismart.service.RecordService;
import com.aminos.callismart.utils.AliOSSUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;

//上传模块控制器
@RestController
@CrossOrigin(origins = "*", allowedHeaders = "*")
public class UploadController {
    private final RecordService recordService;
    private final AliOSSUtils aliOSSUtils;
    private final AlgorithmClient algorithmClient;

    public UploadController(RecordService recordService, AliOSSUtils aliOSSUtils, AlgorithmClient algorithmClient) {
        this.recordService = recordService;
        this.aliOSSUtils = aliOSSUtils;
        this.algorithmClient = algorithmClient;
    }

    //上传接口
    @PostMapping("/upload/{id}")
    public Result upload(@PathVariable Integer id,
                         @RequestParam Short font,
                         @RequestParam MultipartFile image) {
        if (image == null || image.isEmpty()) {
            return Result.error("请选择一张照片");
        }

        Path requestDir = null;
        try {
            requestDir = algorithmClient.createRequestDirectory();
            Path inputImage = requestDir.resolve("upload" + extensionOf(image.getOriginalFilename()));
            try (InputStream inputStream = image.getInputStream()) {
                Files.copy(inputStream, inputImage);
            }

            AlgorithmResult evaluation = algorithmClient.evaluate(inputImage, font, requestDir);

            //练习图片的url地址
            String exurl = aliOSSUtils.upload(image);
            String reurl = aliOSSUtils.upload(evaluation.resultImage(), "evaluation.jpg");

            //进行数据库记录
            Record record=recordService.upload(id,font,evaluation.word(),exurl,evaluation.score(),reurl);
            //返回评测结果
            return Result.success(record);
        } catch (AlgorithmException e) {
            e.printStackTrace();
            return Result.error("抱歉，该字尚未录入字库或算法评测失败");
        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("上传失败，请稍后重试");
        } finally {
            deleteDirectoryQuietly(requestDir);
        }

    }

    private String extensionOf(String filename) {
        if (filename == null) {
            return ".jpg";
        }
        int dotIndex = filename.lastIndexOf('.');
        if (dotIndex < 0 || dotIndex == filename.length() - 1) {
            return ".jpg";
        }
        return filename.substring(dotIndex);
    }

    private void deleteDirectoryQuietly(Path directory) {
        if (directory == null || !Files.exists(directory)) {
            return;
        }
        try {
            Files.walk(directory)
                    .sorted(Comparator.reverseOrder())
                    .forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException ignored) {
                        }
                    });
        } catch (IOException ignored) {
        }
    }

}
