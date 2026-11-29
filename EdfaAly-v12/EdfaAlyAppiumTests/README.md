# EdfaAly Android - UI Tests (Appium)

## ليه Appium مش Selenium عادي؟

الفرونت إند بتاع المشروع تطبيق أندرويد native، والسيلينيوم العادي (Selenium WebDriver)
بيشتغل على صفحات الويب بس وبيقدرش يتعامل مع تطبيقات الموبايل. **Appium** هو أداة
عائلة السيلينيوم المخصصة للموبايل: نفس بروتوكول WebDriver ونفس أسلوب الكتابة
(findElement / click / sendKeys) — الفرق الوحيد إن الدرايفر بيوصّل الأوامر
للتطبيق على موبايل أو إيموليتور بدل متصفح.

## المتطلبات

1. JDK 17 + Maven
2. Node.js، وبعدين:
   ```
   npm install -g appium
   appium driver install uiautomator2
   appium        # بيشغل سيرفر Appium على http://127.0.0.1:4723
   ```
3. إيموليتور أندرويد شغال (أو موبايل حقيقي متوصل بوضع USB Debugging)
4. ملف الـ APK بتاع التطبيق (من `app/build/outputs/apk/debug/app-debug.apk` بعد ما تبني مشروع الأندرويد)
5. الباك إند شغال + بيانات seed (عشان حسابات الاختبار موجودة)

## التشغيل

```
set EDFAALY_APK=C:\path\to\app-debug.apk      (Windows)
export EDFAALY_APK=/path/to/app-debug.apk     (Linux/Mac)

mvn test
```

متغيرات اختيارية: `APPIUM_URL` و `ANDROID_DEVICE` (افتراضي emulator-5554).

## الاختبارات (8 اختبارات في 4 كلاسات)

| الكلاس | السيناريو |
|---|---|
| RiderLoginTest | دخول راكب صح يفتح الرئيسية / حقول فاضية تفضل في الشاشة / باسورد غلط يفضل في الشاشة |
| DriverLoginTest | دخول سائق صح يفتح رئيسية السائق / حقول فاضية تفضل في الشاشة |
| RiderPaymentFlowTest | سيناريو دفع كامل: دخول → كود يدوي ABC1234 → محفظة → تأكيد → شاشة نجاح. وكود غلط يظهر رسالة خطأ |
| DriverTripFlowTest | سيناريو مشوار كامل: دخول → بدء مشوار → شاشة المشوار النشط → إنهاء → رجوع للرئيسية |

## ملاحظات على الكود الحالي (اتكشفت أثناء كتابة الاختبارات)

- شاشة دخول الراكب بتستخدم الـ id بتاع حقل الفيزا (`etVisa`) كحقل باسورد — التعليق
  ده موجود في `RiderLoginActivity` نفسه. الاختبارات مبنية على الوضع الحالي؛ لو اتضاف
  حقل `etPassword` منفصل، حدّثي `RiderLoginTest` و `RiderPaymentFlowTest`.
- كل الـ IDs المستخدمة في الاختبارات مأخوذة من ملفات الـ XML الحقيقية للتطبيق.
