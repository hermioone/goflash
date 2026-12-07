package com.goflash.api.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.goflash.api.common.ApiException;
import com.goflash.api.common.PageResult;
import com.goflash.api.config.AppProperties;
import com.goflash.api.entity.Media;
import com.goflash.api.mapper.MediaMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class MediaService {
    private static final DateTimeFormatter TS_FMT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

    private final MediaMapper mediaMapper;
    private final AppProperties appProperties;

    public Media upload(MultipartFile file, String userId, String dir) {
        if (file == null || file.isEmpty()) {
            throw ApiException.badRequest("Uploaded file cannot be empty");
        }
        String original = file.getOriginalFilename();
        String ext = extractExt(original);
        String relPath = saveBytes(file, ext, dir);

        Media media = new Media();
        media.setId(UUID.randomUUID().toString());
        media.setFile(relPath);
        media.setExt(ext);
        media.setUserId(userId);
        media.setCreatedAt(LocalDateTime.now());
        mediaMapper.insert(media);
        return media;
    }

    public Media uploadAvatar(MultipartFile file, String userId) {
        Media existing = mediaMapper.selectOne(new LambdaQueryWrapper<Media>().eq(Media::getMemberId, userId));
        if (existing != null) {
            deleteFileQuietly(existing.getFile());
            mediaMapper.deleteById(existing.getId());
        }
        Media media = upload(file, userId, "avatars");
        media.setMemberId(userId);
        mediaMapper.updateById(media);
        return media;
    }

    public Media saveFromClasspath(String resourceName, String dir, String userId) {
        ClassPathResource res = new ClassPathResource("media/" + resourceName);
        if (!res.exists()) {
            throw new IllegalStateException("Classpath media not found: " + resourceName);
        }
        String ext = extractExt(resourceName);
        String filename = LocalDateTime.now().format(TS_FMT) + UUID.randomUUID().toString().replace("-", "").substring(0, 8) + ext;
        String relPath = (dir != null && !dir.isBlank()) ? dir + "/" + filename : filename;
        Path target = Paths.get(appProperties.getUploadDir()).resolve(relPath).toAbsolutePath();
        try {
            Files.createDirectories(target.getParent());
            try (InputStream in = res.getInputStream()) {
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            throw new RuntimeException("Failed to copy classpath media: " + resourceName, e);
        }
        Media media = new Media();
        media.setId(UUID.randomUUID().toString());
        media.setFile(relPath);
        media.setExt(ext);
        media.setUserId(userId);
        media.setCreatedAt(LocalDateTime.now());
        mediaMapper.insert(media);
        return media;
    }

    public ResponseEntity<Resource> loadImage(String id, String ext) {
        Media media = mediaMapper.selectById(id);
        if (media == null) {
            throw ApiException.notFound("Image not found");
        }
        Path path = Paths.get(appProperties.getUploadDir()).resolve(media.getFile()).toAbsolutePath();
        if (!Files.exists(path)) {
            throw ApiException.notFound("Image file missing on disk");
        }
        String contentType = probeContentType(path, media.getExt());
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .body(new FileSystemResource(path));
    }

    public ResponseEntity<Resource> loadDefaultAvatar() {
        ClassPathResource res = new ClassPathResource("media/avatar.png");
        if (!res.exists()) {
            throw ApiException.notFound("Default avatar not found");
        }
        return ResponseEntity.ok()
                .contentType(MediaType.IMAGE_PNG)
                .body(res);
    }

    public PageResult<Media> paginate(long page, long limit) {
        Page<Media> p = mediaMapper.selectPage(new Page<>(page, limit),
                new LambdaQueryWrapper<Media>().orderByDesc(Media::getCreatedAt));
        return PageResult.of(p, p.getRecords());
    }

    public Media detail(String id) {
        Media m = mediaMapper.selectById(id);
        if (m == null) throw ApiException.notFound("Media not found");
        return m;
    }

    public void delete(List<String> ids) {
        if (ids == null || ids.isEmpty()) return;
        List<Media> list = mediaMapper.selectBatchIds(ids);
        for (Media m : list) {
            deleteFileQuietly(m.getFile());
        }
        mediaMapper.deleteBatchIds(ids);
    }

    private String saveBytes(MultipartFile file, String ext, String dir) {
        String filename = LocalDateTime.now().format(TS_FMT) + UUID.randomUUID().toString().replace("-", "").substring(0, 8) + ext;
        String relPath = (dir != null && !dir.isBlank()) ? dir + "/" + filename : filename;
        Path target = Paths.get(appProperties.getUploadDir()).resolve(relPath).toAbsolutePath();
        try {
            Files.createDirectories(target.getParent());
            file.transferTo(target);
            return relPath;
        } catch (IOException e) {
            throw new RuntimeException("Failed to store uploaded file", e);
        }
    }

    private void deleteFileQuietly(String relPath) {
        if (relPath == null || relPath.isBlank()) return;
        try {
            Files.deleteIfExists(Paths.get(appProperties.getUploadDir()).resolve(relPath).toAbsolutePath());
        } catch (IOException ignored) {
        }
    }

    private String extractExt(String filename) {
        if (filename == null || !filename.contains(".")) return ".png";
        return filename.substring(filename.lastIndexOf('.')).toLowerCase();
    }

    private String probeContentType(Path path, String ext) {
        try {
            String probed = Files.probeContentType(path);
            if (probed != null) return probed;
        } catch (IOException ignored) {
        }
        if (".webp".equalsIgnoreCase(ext)) return "image/webp";
        if (".jpg".equalsIgnoreCase(ext) || ".jpeg".equalsIgnoreCase(ext)) return "image/jpeg";
        if (".gif".equalsIgnoreCase(ext)) return "image/gif";
        if (".svg".equalsIgnoreCase(ext)) return "image/svg+xml";
        return "image/png";
    }
}
