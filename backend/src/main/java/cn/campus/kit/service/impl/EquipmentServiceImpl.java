package cn.campus.kit.service.impl;

import cn.campus.kit.common.*;
import cn.campus.kit.dto.*;
import cn.campus.kit.entity.Equipment;
import cn.campus.kit.mapper.EquipmentMapper;
import cn.campus.kit.service.EquipmentService;
import cn.campus.kit.vo.EquipmentVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** 器材资料与库存共用同一行锁，防止管理员改总量时覆盖并发借还。 */
@Service
public class EquipmentServiceImpl implements EquipmentService {
    private final EquipmentMapper items;
    private final FileStore store;

    @Autowired
    public EquipmentServiceImpl(EquipmentMapper items, FileStore store) {
        this.items = items;
        this.store = store;
    }

    public EquipmentVO get(long id) {
        var found = items.find(id);
        if (found == null) throw new BizException(404, "器材不存在");
        return found;
    }

    public PageResult<EquipmentVO> list(EquipmentQuery q, int page, int size) {
        return PageResult.query(page, size, () -> items.search(q));
    }

    @Transactional
    public EquipmentVO create(EquipmentForm input) {
        Equipment item = input.toEntity();
        items.insert(item);
        return get(item.id);
    }

    @Transactional
    public EquipmentVO update(long id, EquipmentForm input) {
        Equipment old = lockExisting(id);
        int inUse = old.total - old.available;
        if (input.total() < inUse) throw new BizException(409, "已有 " + inUse + " 件借出，总数不能更少");
        Equipment item = input.toEntity();
        item.id = id;
        item.available = item.total - inUse;
        items.update(item);
        return get(id);
    }

    @Transactional
    public void delete(long id) {
        Equipment item = lockExisting(id);
        items.delete(id);
        store.retireImage(item.coverUrl);
    }

    private Equipment lockExisting(long id) {
        Equipment item = items.lock(id);
        if (item == null) throw new BizException(404, "器材不存在");
        return item;
    }
}
