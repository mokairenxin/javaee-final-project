package cn.campus.kit.dto;

import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

/** 列表与导出共用相同的筛选、排序条件。用户范围不接受外部传参。 */
public record LoanQuery(
        @Size(max = 100, message = "关键词最多 100 字") String keyword,
        @Pattern(regexp = "|PENDING|BORROWED|RETURNING|RETURNED|CANCELLED|REJECTED", message = "借用状态无效") String status,
        @Pattern(regexp = "|id|dueDate", message = "不支持此排序字段") String sort,
        @Pattern(regexp = "|asc|desc", message = "排序方向只能是 asc 或 desc") String order
) {
    /** 关键字中的 SQL 通配符视为普通文本，与 XML 中的 ESCAPE '!' 成对使用。 */
    public String likePattern() {
        if (keyword == null || keyword.isBlank()) {
            return null;
        }
        return "%" + keyword.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
    }
}
