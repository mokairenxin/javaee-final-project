package cn.campus.kit.mapper;

import cn.campus.kit.entity.Attachment;
import java.util.List;

public interface AttachmentMapper {
    Attachment find(long id);
    List<String> keys(long loanId);
    void insert(long loanId, String name, String key);
}
