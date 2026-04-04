package org.example.feign;

import org.example.common.Result;
import org.example.entity.File;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@FeignClient(name = "file-service", url = "${file-service.url:http://localhost:8802}")
public interface FileServiceClient {

    @GetMapping("/file/minio/preview/{id}")
    Result<String> getPreviewUrl(@PathVariable("id") Long id);

    @PostMapping("/file/minio/batch")
    Result<List<File>> getFilesByIds(@RequestBody List<Long> fileIds);

    @DeleteMapping("/file/minio/batch")
    Result<Void> deleteFilesByIds(@RequestBody List<Long> fileIds);
}
