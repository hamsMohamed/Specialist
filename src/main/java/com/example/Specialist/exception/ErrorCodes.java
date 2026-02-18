package com.example.Specialist.exception;

public enum ErrorCodes {

    DUPLICATE_RESOURCE("100", "Resource already exists"),
    DUPLICATE_SERVICE_NAME("101", "service name is already exists"),
    DUPLICATE_USERNAME("102", "اسم المستخدم موجود من قبل"),
    DUPLICATE_SUBSCRIPTION_EMAIL("103", "this email is already exist"),
    DUPLICATE_DOCUMENT_TYPE_SERVICE("104", "نوع المرفق موجود من قبل على هذه الخدمة"),
    DUPLICATE_ROLE("110", "الدور الوظيفى موجود من قبل لهذا المستخدم"),
    DUPLICATE_TOKEN("111", "هذا الجهاز مسجل بالفعل علي المستخدم"),
    RELATED_RESOURCE("200", "لا يمكن الحذف يوجد بيانات مرتبطه"),
    BUSINESS_VALIDATION("300", "Resource Violates Business Validation");






    private String code;
    private String desc;

    ErrorCodes(String code, String desc) {
        this.code = code;
        this.desc = desc;
    }

    public String getCode() {
        return this.code;
    }

    public String getDesc() {
        return this.desc;
    }
}
