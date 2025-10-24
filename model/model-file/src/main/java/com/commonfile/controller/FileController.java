package com.commonfile.controller;

import com.commonfile.handler.FileHandler;
import com.mall.common.Result;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;

@RestController
@RequestMapping(value = "/file")
public class FileController {

    private final FileHandler fileHandler;

    public FileController(FileHandler fileHandler) {
        this.fileHandler = fileHandler;
    }

    @Value("${cephurl}")
    private String cephurl;

    /***
     * 文件上传
     */
    @PostMapping(value = "/upload")
    public Result<String> upload(MultipartFile file) throws IOException {
        //上传
        fileHandler.upload(file.getOriginalFilename(),file.getBytes());
        return Result.success("success",cephurl+file.getOriginalFilename());
    }

    /***
     * 下载
     */
    @GetMapping(value = "/download/{filename}")
    public void download(@PathVariable String filename, HttpServletResponse response) throws IOException {
        //下载
        byte[] bytes = fileHandler.download(filename);
        //输出文件
        ServletOutputStream os = response.getOutputStream();
        os.write(bytes);
    }

    /***
     * 删除
     */
    @DeleteMapping(value = "/delete/{filename}")
    public Result<String> delete(@PathVariable String filename) {
        //删除
        fileHandler.delete(filename);
        return Result.success("success");
    }

}
