package cn.campus.kit.service;

import cn.campus.kit.common.PageResult;
import cn.campus.kit.dto.*;
import cn.campus.kit.vo.EquipmentVO;

public interface EquipmentService {
    EquipmentVO get(long id);
    PageResult<EquipmentVO> list(EquipmentQuery query, int pageNum, int pageSize);
    EquipmentVO create(EquipmentForm input);
    EquipmentVO update(long id, EquipmentForm input);
    void delete(long id);
}
