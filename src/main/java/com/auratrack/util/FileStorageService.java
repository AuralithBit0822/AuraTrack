package com.auratrack.util;
import com.auratrack.exception.BusinessException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;
import java.io.IOException;
import java.nio.file.*;
import java.util.UUID;
@Service @Slf4j
public class FileStorageService {
    @Value("${auratrack.upload.dir:uploads}") private String uploadDir;
    public String store(MultipartFile f, String sub) {
        if (f==null||f.isEmpty()) return null;
        try {
            String orig = StringUtils.cleanPath(f.getOriginalFilename()!=null?f.getOriginalFilename():"file");
            String ext = orig.contains(".")?orig.substring(orig.lastIndexOf(".")):"";
            String name = UUID.randomUUID()+ext;
            Path dir = Paths.get(uploadDir,sub).toAbsolutePath().normalize();
            Files.createDirectories(dir);
            Files.copy(f.getInputStream(),dir.resolve(name),StandardCopyOption.REPLACE_EXISTING);
            return sub+"/"+name;
        } catch (IOException e) { throw new BusinessException("File upload failed: "+e.getMessage()); }
    }
}
