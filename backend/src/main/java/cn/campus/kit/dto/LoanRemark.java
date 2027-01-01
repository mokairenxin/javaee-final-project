package cn.campus.kit.dto;

import jakarta.validation.constraints.Size;

public record LoanRemark(@Size(max = 200, message = "备注最多 200 字") String remark) {
    public String text() {
        return remark == null ? "" : remark.strip();
    }
}
