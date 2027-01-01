package cn.campus.kit.service;

import cn.campus.kit.dto.CategoryForm;
import cn.campus.kit.vo.CategoryVO;
import java.util.List;

public interface CategoryService {
    List<CategoryVO> list();
    CategoryVO get(long id);
    void create(CategoryForm form);
    void update(long id, CategoryForm form);
    void delete(long id);
}
