package cn.campus.kit.mapper;

import cn.campus.kit.dto.CategoryForm;
import cn.campus.kit.vo.CategoryVO;
import java.util.List;

public interface CategoryMapper {
    List<CategoryVO> list();
    CategoryVO find(long id);
    void insert(CategoryForm form);
    int update(long id, CategoryForm form);
    int delete(long id);
}
