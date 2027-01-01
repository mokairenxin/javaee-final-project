package cn.campus.kit.mapper;

import cn.campus.kit.dto.EquipmentQuery;
import cn.campus.kit.entity.Equipment;
import cn.campus.kit.vo.EquipmentVO;
import java.util.List;

public interface EquipmentMapper {
    List<EquipmentVO> search(EquipmentQuery query);
    EquipmentVO find(long id);
    Equipment lock(long id);
    void insert(Equipment item);
    void update(Equipment item);
    void updateCover(long id, String url);
    void delete(long id);
}
