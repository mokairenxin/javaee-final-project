package cn.campus.kit.dto;

import jakarta.validation.constraints.Future;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

/** 新建和修改申请共用，忽略客户端提供的身份与状态。 */
public record LoanRequest(
        @Positive(message = "请选择器材") long equipmentId,
        @Positive(message = "借用数量至少为 1") int quantity,
        @NotNull(message = "请选择归还日期") @Future(message = "归还日期需晚于今天") LocalDate dueDate,
        @NotBlank(message = "请填写借用用途") @Size(max = 200, message = "用途最多 200 字") String purpose
) {}
