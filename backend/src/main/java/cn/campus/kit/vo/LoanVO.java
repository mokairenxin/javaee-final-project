package cn.campus.kit.vo;

import cn.campus.kit.entity.LoanStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** 借用单只包含展示所需的用户、器材和附件信息，禁止透出密码或附件存储路径。 */
public class LoanVO {
    public long id;
    public long equipmentId;
    public long userId;
    public int quantity;
    public LocalDate dueDate;
    public String purpose;
    public LoanStatus status;
    public String remark;
    public LocalDateTime createdAt;
    public LocalDateTime updatedAt;
    public Item equipment;
    public Borrower user;
    public List<Attachment> attachments = new ArrayList<>();

    public static class Item {
        public long id;
        public String name;
        public String code;
        public String location;
        public String coverUrl;
    }

    public static class Borrower {
        public long id;
        public String username;
        public String name;
    }

    public static class Attachment {
        public long id;
        public String name;
    }
}
