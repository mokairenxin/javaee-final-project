package cn.campus.kit.service;

import cn.campus.kit.vo.EquipmentVO;
import cn.campus.kit.vo.UserVO;
import java.nio.file.Path;
import org.springframework.web.multipart.MultipartFile;

public interface FileService {
    record Download(String name, String type, Path path) {}
    UserVO avatar(MultipartFile file);
    EquipmentVO cover(long equipmentId, MultipartFile file);
    void attach(long loanId, MultipartFile[] files);
    Download download(long id);
    Download image(String key);
    void scheduleCleanup(long loanId);
}
