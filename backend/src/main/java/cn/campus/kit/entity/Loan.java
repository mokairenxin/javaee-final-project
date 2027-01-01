package cn.campus.kit.entity;

import java.time.LocalDate;

/** 借用单写模型。申请人、状态和主键均由服务端赋值。 */
public class Loan {
    public Long id;
    public long userId;
    public long equipmentId;
    public int quantity;
    public LocalDate dueDate;
    public String purpose;
    public LoanStatus status;
}
