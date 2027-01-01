package cn.campus.kit.vo;

public record EquipmentVO(long id, String name, String code, long categoryId, String categoryName,
                          int total, int available, String location, String description, String coverUrl) {}
