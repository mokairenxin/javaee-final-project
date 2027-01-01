package cn.campus.kit.entity;

/** 使用数据库生成的主键标记新建的器材，余量只由服务器管理。 */
public class Equipment {
    public Long id;
    public String code;
    public String name;
    public Long categoryId;
    public int total;
    public int available;
    public String location;
    public String description;
    public String coverUrl;
}
