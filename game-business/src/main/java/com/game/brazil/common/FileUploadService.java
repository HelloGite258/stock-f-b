package com.game.brazil.common;

import org.springframework.web.multipart.MultipartFile;

public interface FileUploadService {

    String saveFileLocal(MultipartFile file);

}
