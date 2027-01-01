package cn.campus.kit.controller;

import cn.campus.kit.common.*;
import cn.campus.kit.dto.*;
import cn.campus.kit.security.AdminOnly;
import cn.campus.kit.service.EquipmentService;
import cn.campus.kit.vo.EquipmentVO;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/equipment")
public class EquipmentController {
    private final EquipmentService items;
    public EquipmentController(EquipmentService items) { this.items = items; }

    @GetMapping
    public Result<PageResult<EquipmentVO>> list(@Valid @ModelAttribute EquipmentQuery query,
            @RequestParam(defaultValue="1") int pageNum, @RequestParam(defaultValue="12") int pageSize) {
        return Result.ok(items.list(query, pageNum, pageSize));
    }

    @GetMapping("/{id}")
    public Result<EquipmentVO> detail(@PathVariable long id) { return Result.ok(items.get(id)); }

    @AdminOnly
    @PostMapping
    public Result<EquipmentVO> create(@Valid @RequestBody EquipmentForm form) {
        return Result.ok(items.create(form));
    }

    @AdminOnly
    @PutMapping("/{id}")
    public Result<EquipmentVO> update(@PathVariable long id, @Valid @RequestBody EquipmentForm form) {
        return Result.ok(items.update(id, form));
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        items.delete(id);
        return Result.ok();
    }
}
