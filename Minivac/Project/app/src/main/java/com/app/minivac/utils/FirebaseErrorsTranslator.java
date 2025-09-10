package com.app.minivac.utils;

import com.google.firebase.auth.FirebaseAuthException;

import java.util.HashMap;
import java.util.Map;

public class FirebaseErrorsTranslator {

    private static final Map<String, String> farsiErrorMessages = new HashMap<>();

    static {
        // Common Firebase Auth error codes and their Farsi translations
        farsiErrorMessages.put("ERROR_INVALID_EMAIL", "فرمت ایمیل نامعتبر است.");
        farsiErrorMessages.put("ERROR_WRONG_PASSWORD", "رمز عبور اشتباه است.");
        farsiErrorMessages.put("ERROR_USER_NOT_FOUND", "کاربری با این ایمیل یافت نشد.");
        farsiErrorMessages.put("ERROR_USER_DISABLED", "حساب کاربری شما غیرفعال شده است.");
        farsiErrorMessages.put("ERROR_EMAIL_ALREADY_IN_USE", "این ایمیل قبلاً ثبت شده است.");
        farsiErrorMessages.put("ERROR_WEAK_PASSWORD", "رمز عبور باید حداقل ۶ کاراکتر باشد.");
        farsiErrorMessages.put("ERROR_OPERATION_NOT_ALLOWED", "این عملیات در حال حاضر مجاز نیست. لطفاً با پشتیبانی تماس بگیرید.");
        farsiErrorMessages.put("ERROR_TOO_MANY_REQUESTS", "تعداد درخواست‌ها زیاد است. لطفاً بعداً دوباره امتحان کنید.");
        farsiErrorMessages.put("ERROR_NETWORK_REQUEST_FAILED", "خطا در اتصال به اینترنت. لطفاً اتصال خود را بررسی کنید.");
        farsiErrorMessages.put("ERROR_REQUIRES_RECENT_LOGIN", "این عملیات نیاز به ورود مجدد دارد. لطفاً دوباره وارد شوید.");
        farsiErrorMessages.put("ERROR_INVALID_CUSTOM_TOKEN", "توکن سفارشی نامعتبر است.");
        farsiErrorMessages.put("ERROR_CUSTOM_TOKEN_MISMATCH", "توکن سفارشی با ID کاربری مطابقت ندارد.");
        farsiErrorMessages.put("ERROR_NO_SUCH_PROVIDER", "این روش ورود پشتیبانی نمی‌شود.");
        farsiErrorMessages.put("ERROR_INVALID_CREDENTIAL", "رمز عبور اشتباه است."); //"اعتبارنامه نامعتبر است.");
        farsiErrorMessages.put("ERROR_CREDENTIAL_ALREADY_IN_USE", "این اعتبارنامه قبلاً توسط حساب دیگری استفاده شده است.");
        farsiErrorMessages.put("ERROR_PROVIDER_ALREADY_LINKED", "این حساب قبلاً به ارائه‌دهنده دیگری متصل شده است.");
        farsiErrorMessages.put("ERROR_MISSING_EMAIL", "ایمیل الزامی است.");
        farsiErrorMessages.put("ERROR_MISSING_PASSWORD", "رمز عبور الزامی است.");
        farsiErrorMessages.put("ERROR_INVALID_ACTION_CODE", "کد عمل نامعتبر یا منقضی شده است.");
        farsiErrorMessages.put("ERROR_EXPIRED_ACTION_CODE", "کد عمل منقضی شده است.");


        farsiErrorMessages.put("ERROR_INVALID_RECIPIENT_EMAIL", "ایمیل گیرنده نامعتبر است.");
        farsiErrorMessages.put("ERROR_USER_TOKEN_EXPIRED", "نشست کاربری منقضی شده است. لطفا دوباره وارد شوید.");
        farsiErrorMessages.put("ERROR_ACCOUNT_EXISTS_WITH_DIFFERENT_CREDENTIAL", "حسابی با این ایمیل و اعتبارنامه متفاوت وجود دارد.");
    }

    public static String getFarsiErrorMessage(Exception e) {
        if (e instanceof FirebaseAuthException) {
            String errorCode = ((FirebaseAuthException) e).getErrorCode();
            if (farsiErrorMessages.containsKey(errorCode)) {
                return farsiErrorMessages.get(errorCode);
            }
        }
       // return "خطای ناشناخته رخ داد: " + e.getMessage();
        return "خطای ناشناخته رخ داد، از فعال بودن فیلتر شکن مطمئن شوید.";
    }
}