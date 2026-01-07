package com.game.brazil.common;

import com.game.enums.ServiceErrorCode;
import com.game.err.ServiceBaseException;
import com.game.utils.StringUtils;
import com.game.utils.formatting.ProResult;
import io.swagger.annotations.Api;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("common")
@Api(tags = "文件上传")
public class CommonController {

    @Autowired
    private FileUploadService fileUploadService;

    @PostMapping("/upload")
    public ProResult<?> upload(@RequestParam("file") MultipartFile file) {
        return ProResult.success(fileUploadService.saveFileLocal(file));
    }
}
