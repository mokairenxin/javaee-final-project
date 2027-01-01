package cn.campus.kit.service.impl;

import cn.campus.kit.common.BizException;
import cn.campus.kit.service.FileService.Download;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import javax.imageio.ImageIO;
import org.slf4j.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.*;
import org.springframework.web.multipart.MultipartFile;

/** 图片与私有借单凭证分目录保存；只把服务端生成的随机文件名用于寻址。 */
@Component
public class FileStore {
    private static final Logger log = LoggerFactory.getLogger(FileStore.class);
    static final String PUBLIC = "/api/images/";
    private static final Map<String, String> TYPES = Map.of("jpg","image/jpeg",
        "png","image/png", "gif","image/gif", "pdf","application/pdf");
    private final Path root;

    public FileStore(@Value("${kit.uploads}") String directory) {
        root = Path.of(directory).toAbsolutePath().normalize();
    }

    static String name(MultipartFile part) {
        var original = part.getOriginalFilename();
        if (original == null || original.isBlank() || original.length() > 128
                || original.matches(".*[/\\\\].*") || original.chars().anyMatch(Character::isISOControl)) {
            throw new BizException(400, "请使用不超过128字且不含路径的文件名");
        }
        return original;
    }

    /** 同时检查类型、图片尺寸和内容，限制文件解码时的内存占用。 */
    private String check(MultipartFile file, boolean image, int maxMB) throws IOException {
        if (file.isEmpty() || file.getSize() > maxMB * 1024L * 1024) {
            throw new BizException(400, "文件不能为空且不能超过 " + maxMB + " MB");
        }
        String filename = name(file).toLowerCase(Locale.ROOT);
        int dot = filename.lastIndexOf('.');
        if (dot < 1) throw new BizException(400, "缺少文件扩展名");
        String ext = filename.substring(dot + 1);
        if (ext.equals("jpeg")) ext = "jpg";
        if (!TYPES.containsKey(ext) || image && "pdf".equals(ext)) {
            throw new BizException(400, "文件类型不支持");
        }
        try (var input = file.getInputStream()) {
            if ("pdf".equals(ext)) {
                if (!Arrays.equals(input.readNBytes(5), new byte[]{'%', 'P', 'D', 'F', '-'})) {
                    throw new BizException(400, "PDF 文件格式错误");
                }
            } else try (var in = ImageIO.createImageInputStream(input)) {
                var readers = ImageIO.getImageReaders(in);
                if (!readers.hasNext()) throw new BizException(400, "无法读取图片");
                var reader = readers.next();
                try {
                    reader.setInput(in);
                    String format = reader.getFormatName().toLowerCase(Locale.ROOT).replace("jpeg", "jpg");
                    if (!format.equals(ext) || (long) reader.getWidth(0) * reader.getHeight(0) > 16_000_000) {
                        throw new BizException(400, "图片类型不符或尺寸超过1600万像素");
                    }
                    reader.read(0);
                } finally {
                    reader.dispose();
                }
            }
        } catch (IOException e) {
            throw new BizException(400, "文件内容损坏，请重新选择");
        }
        return ext;
    }

    String save(MultipartFile part, boolean image, int maxMB) {
        try {
            var key = UUID.randomUUID().toString().replace("-", "") + "." + check(part, image, maxMB);
            Path target = resolve(key, image);
            Files.createDirectories(target.getParent());
            cleanup(target, false);
            try (var input = part.getInputStream()) {
                Files.copy(input, target);
            }
            return key;
        } catch (IOException ex) {
            log.error("上传写入失败", ex);
            throw new BizException(500, "无法保存文件");
        }
    }

    private Path resolve(String key, boolean image) {
        if (!key.matches("[0-9a-f]{32}\\.(jpg|png|gif|pdf)")) throw new BizException(404, "文件不存在");
        return root.resolve(image ? "images" : "private").resolve(key);
    }

    Download open(String key, String filename, boolean image) {
        var path = resolve(key, image);
        if (!Files.isRegularFile(path, LinkOption.NOFOLLOW_LINKS)) throw new BizException(404, "文件不存在");
        return new Download(filename, TYPES.get(key.substring(33)), path);
    }

    void retireImage(String url) {
        if (url != null && url.startsWith(PUBLIC)) cleanup(resolve(url.substring(PUBLIC.length()), true), true);
    }

    void retireAttachment(String key) { cleanup(resolve(key, false), true); }

    /** 事务提交后清除旧文件，回滚后清除刚写入的文件。 */
    private void cleanup(Path file, boolean onCommit) {
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCompletion(int status) {
                if (status != (onCommit ? STATUS_COMMITTED : STATUS_ROLLED_BACK)) return;
                try {
                    Files.deleteIfExists(file);
                } catch (IOException e) {
                    log.warn("文件清理失败 {}", file.getFileName(), e);
                }
            }
        });
    }
}
