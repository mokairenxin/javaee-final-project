package cn.campus.kit.entity;

/** 借用单的持久化状态及报表文字。 */
public enum LoanStatus {
    PENDING("待审批"), BORROWED("借用中"), RETURNING("待验收"),
    RETURNED("已归还"), REJECTED("已拒绝"), CANCELLED("已取消");

    private final String label;

    LoanStatus(String label) {
        this.label = label;
    }

    public String label() {
        return label;
    }
}
