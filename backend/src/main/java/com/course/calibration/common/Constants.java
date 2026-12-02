package com.course.calibration.common;

public final class Constants {

    private Constants() {
    }

    public static final String RESULT_PASS = "合格";

    public static final String RESULT_FAIL = "不合格";

    /** 分页每页最大条数，防止一次拉取过多数据 */
    public static final int MAX_PAGE_SIZE = 100;

    /**
     * 根据判定结果生成检测结论文字。
     */
    public static String conclusion(String result) {
        return RESULT_PASS.equals(result)
                ? "经检定，该设备实测数据在允许范围内，检定结果：合格。"
                : "经检定，该设备实测数据超出允许范围，检定结果：不合格。";
    }
}
