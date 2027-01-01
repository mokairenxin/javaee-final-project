package cn.campus.kit.dto;

import cn.campus.kit.entity.LoanStatus;

import static cn.campus.kit.entity.LoanStatus.*;

/** 每个动作只能由指定角色触发，并且只允许单向流转。 */
public enum LoanAction {
    APPROVE(PENDING, BORROWED, true),
    REJECT(PENDING, REJECTED, true),
    CANCEL(PENDING, CANCELLED, false),
    REQUEST_RETURN(BORROWED, RETURNING, false),
    CONFIRM_RETURN(RETURNING, RETURNED, true);

    public final LoanStatus from;
    public final LoanStatus to;
    public final boolean admin;

    LoanAction(LoanStatus from, LoanStatus to, boolean admin) {
        this.from = from;
        this.to = to;
        this.admin = admin;
    }
}
