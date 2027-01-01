package cn.campus.kit.controller;

import cn.campus.kit.common.Result;
import cn.campus.kit.dto.CategoryForm;
import cn.campus.kit.security.AdminOnly;
import cn.campus.kit.service.CategoryService;
import cn.campus.kit.vo.CategoryVO;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {
    private final CategoryService categories;
    public CategoryController(CategoryService categories) { this.categories = categories; }

    @GetMapping
    public Result<List<CategoryVO>> list() { return Result.ok(categories.list()); }

    @GetMapping("/{id}")
    public Result<CategoryVO> get(@PathVariable long id) { return Result.ok(categories.get(id)); }

    @AdminOnly
    @PostMapping
    public Result<Void> create(@RequestBody @Valid CategoryForm input) {
        categories.create(input);
        return Result.ok();
    }

    @AdminOnly
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable long id, @RequestBody @Valid CategoryForm input) {
        categories.update(id, input);
        return Result.ok();
    }

    @AdminOnly
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable long id) {
        categories.delete(id);
        return Result.ok();
    }
}
