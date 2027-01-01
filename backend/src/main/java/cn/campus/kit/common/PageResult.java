package cn.campus.kit.common;

import com.github.pagehelper.PageHelper;
import java.util.List;
import java.util.function.Supplier;

/** 将分页上下文限制在一次查询内，避免线程复用时影响后续请求。 */
public record PageResult<T>(List<T> list, long total, int pageNum, int pageSize) {
    public static <T> PageResult<T> query(int pageNum, int pageSize, Supplier<List<T>> select) {
        if (pageNum < 1 || pageNum > 1000000 || pageSize < 1 || pageSize > 100) {
            throw new BizException(400, "页码或每页数量超出范围");
        }
        try (var page = PageHelper.startPage(pageNum, pageSize)) {
            var rows = select.get();
            return new PageResult<>(List.copyOf(rows), page.getTotal(), pageNum, pageSize);
        }
    }
}
