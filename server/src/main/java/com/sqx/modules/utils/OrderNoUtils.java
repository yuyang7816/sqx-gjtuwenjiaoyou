package com.sqx.modules.utils;

import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * @description：TODO
 * @author： qiao
 * @create： 2024/4/8 16:34
 */
public class OrderNoUtils {

    public static String getGeneralOrder() {
        Date date = new Date();
        String newString = String.format("%0" + 4 + "d", (int) ((Math.random() * 9 + 1) * 1000));
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        String format = sdf.format(date);
        return format + newString;
    }


    /*获取后四位（手机号或者银行卡号）*/
    public static String getCardTailNum(String cardNum) {
        StringBuffer tailNum = new StringBuffer();
        if (cardNum != null) {
            int len = cardNum.length();
            for (int i = len - 1; i >= len - 4; i--) {
                tailNum.append(cardNum.charAt(i));
            }
            tailNum.reverse();
        }
        return tailNum.toString();
    }
}
