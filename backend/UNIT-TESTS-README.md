# EdfaAly Backend - Unit Tests

Unit tests كاملة للـ Backend (JUnit 5 + Mockito) — 63 اختبار، كلهم ناجحين ✅

## التغطية

| ملف الاختبار | الكلاس اللي بيختبره | عدد الاختبارات |
|---|---|---|
| AuthServiceTest | التسجيل والدخول (راكب/سائق، لوحة العربية، باسورد غلط، رقم مكرر) | 9 |
| TripServiceTest | بدء/إنهاء المشوار، قفل المشوار القديم تلقائيًا، نافذة سماح الدفع المتأخر | 11 |
| PaymentServiceTest | الدفع بالمحفظة، منع تكرار العملية (clientRequestId)، فشل الرصيد، الدفع المتأخر، بدون مشوار | 7 |
| WalletServiceTest | الشحن والخصم، الرصيد غير الكافي | 6 |
| FeedbackServiceTest | إرسال التقييم، حساب متوسط التقييم، منع تقييم عملية مش بتاعتك | 5 |
| QrCodeServiceTest | إنشاء/تجديد كود QR، حل السائق من الكود | 6 |
| DriverResolutionServiceTest | حل السائق بالـ QR أو الكود اليدوي أو رقم اللوحة | 8 |
| NotificationServiceTest | حفظ الإشعارات وجلبها | 2 |
| HistoryServiceTest | سجل الراكب والسائق واسم الطرف التاني | 4 |
| JwtUtilTest | توليد التوكن والتحقق منه، التوكن المنتهي والمعدّل | 5 |

## التركيب

انسخي فولدر `src/test` جوه فولدر المشروع `EdfaAlyBackend` (جنب `src/main`).
مفيش أي تعديل مطلوب في `pom.xml` — الـ dependencies كلها جاهزة (`spring-boot-starter-test`).

## التشغيل

من جوه فولدر المشروع:

```
mvn test
```

النتيجة المتوقعة:

```
Tests run: 63, Failures: 0, Errors: 0, Skipped: 0
BUILD SUCCESS
```

## ملاحظات

- الاختبارات كلها unit tests نقية: الـ repositories والـ services التابعة بتتعملها mock، فمفيش محتاجة قاعدة بيانات ولا السيرفر يكون شغال.
- كل اختبار مستقل بنفسه ومش بيعتمد على ترتيب التشغيل.
