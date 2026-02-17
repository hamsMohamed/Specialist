package com.example.Specialist.exception;

public enum ErrorCodes {

    DUPLICATE_RESOURCE("100", "Resource already exists"),
    DUPLICATE_SERVICE_NAME("101", "service name is already exists"),
    DUPLICATE_USERNAME("102", "اسم المستخدم موجود من قبل"),
    DUPLICATE_SUBSCRIPTION_EMAIL("103", "this email is already exist"),
    DUPLICATE_DOCUMENT_TYPE_SERVICE("104", "نوع المرفق موجود من قبل على هذه الخدمة"),
    DUPLICATE_OFFER_CATEGORY("105", "تصنيف العروض موجود من قبل"),
    DUPLICATE_SERVICE_CATEGORY("108", "تصنيف الخدمة موجود من قبل"),
    DUPLICATE_SERVICE("109", "الخدمة موجودة من قبل"),
    DUPLICATE_ROLE("110", "الدور الوظيفى موجود من قبل لهذا المستخدم"),
    DUPLICATE_TOKEN("111", "هذا الجهاز مسجل بالفعل علي المستخدم"),
    RELATED_RESOURCE("200", "لا يمكن الحذف يوجد بيانات مرتبطه"),
    BUSINESS_VALIDATION("300", "Resource Violates Business Validation"),
    CHECK_DATE("301", "تاريخ من يجب ان يكون قبل تاريخ الى"),
    ADD_BENEFICIARY("302", "يجب اضافة مستفيد"),
    WRONG_RESERVATION_DATE("307","لا يمكن الحجز في نفس تاريخ اليوم"),
    MOBILE_NUMBER_TIME_OUT("306", "يجب ان يكون الحجز خلال الفتره المحدده");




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
