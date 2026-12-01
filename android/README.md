# ادفعلي — Android XML Layouts

هذا المجلد يحتوي على ملفات **XML جاهزة** لواجهات تطبيق "ادفعلي"، مبنية بنفس التصميم والألوان اللي اتفقنا عليها في النموذج الأولي (interface.html).

## هيكل الملفات

```
app/src/main/
├── AndroidManifest.xml          → تعريف كل الشاشات (Activities)
└── res/
    ├── values/
    │   ├── colors.xml           → ألوان التصميم (الكهرماني/الأزرق الليلي)
    │   ├── dimens.xml           → المقاسات والمسافات
    │   ├── strings.xml          → كل النصوص بالعربي
    │   └── styles.xml           → أنماط الأزرار والعناوين والحقول
    ├── drawable/                → أشكال الأزرار، الكروت، مربع QR
    └── layout/
        ├── activity_rider_login.xml
        ├── activity_rider_home.xml
        ├── activity_rider_payment.xml
        ├── activity_rider_payment_success.xml
        ├── activity_rider_history.xml
        ├── activity_rider_feedback.xml
        ├── activity_driver_login.xml
        ├── activity_driver_home.xml
        ├── activity_driver_notifications.xml
        ├── activity_driver_history.xml
        ├── activity_driver_ratings.xml
        ├── activity_driver_wallet.xml
        ├── activity_rider_manual_entry.xml   → بديل الكاميرا: إدخال كود قصير أو رقم لوحة
        ├── activity_driver_trip_start.xml    → بدء مشوار جديد (من/إلى)
        ├── activity_driver_trip_active.xml   → متابعة المشوار الحالي لحظيًا (إجمالي + عدد ركاب)
        ├── item_history.xml        (عنصر قائمة يُستخدم في RecyclerView)
        ├── item_notification.xml   (عنصر قائمة يُستخدم في RecyclerView)
        └── item_rating.xml         (عنصر قائمة يُستخدم في RecyclerView)
```

## الإضافات الجديدة

**1. الدفع اليدوي (بديل الكاميرا)**
في `activity_rider_home.xml` في زر "أو ادفع يدويًا بكود السائق" بيودّي لـ `activity_rider_manual_entry.xml`، فيها حقل واحد بيقبل إما:
- كود قصير خاص بالسائق (6 خانات، أرقام وحروف) بدل ما يبقى ID طويل صعب الكتابة
- أو رقم لوحة العربية

وبعد البحث بيظهر اسم السائق فوق نفس الشاشة، وبعد التأكيد بينتقل لشاشة `activity_rider_payment.xml` العادية.
في `activity_driver_home.xml` اتضاف عرض الكود القصير بتاع السائق (`tvDriverShortCode`) جنب التقييم، عشان يقوله للراكب أو يوريه له.

**2. نظام "المشوار" (Trip)**
السائق يقدر يجمع مدفوعات أكتر من راكب تحت إجمالي واحد بدل ما كل عملية تتحسب لوحدها:
- `activity_driver_trip_start.xml`: السائق بيكتب نقطة البداية والنهاية (مثال: رمسيس → السلام) ويضغط "بدء مشوار جديد"
- `activity_driver_trip_active.xml`: شاشة حية بتعرض إجمالي المبلغ المجمّع لحد دلوقتي، عدد الركاب اللي دفعوا، وسجل كل عملية حصلت في المشوار ده تحديدًا
- عند الضغط على "إنهاء المشوار": الإجمالي بيتحول تلقائيًا لمحفظة السائق (Wallet)، ويقفل المشوار، وترجع الشاشة الرئيسية تسمح بفتح مشوار جديد من الصفر

**ملحوظة مهمة (مُحدَّثة)**: كل عملية دفع بتحصل والسائق فاتح مشوار بتتربط بـ `trip_id` وتضيف على `totalCollected` بتاع المشوار مباشرة، **والمبلغ بيتحول لمحفظة السائق فورًا مع كل عملية ناجحة** (مش بيستنى قفل المشوار) — عشان يكون الرصيد متاح للسائق أول بأول. إقفال المشوار بس بيوقف العداد ويجهزه لمشوار جديد من الصفر.

## حالة المشروع الحالية

✅ **تم بالكامل**: كل ملفات الـ XML، كل الـ Java Activities (راكب وسائق)، طبقة الشبكة (Retrofit + JWT Interceptor)، الـ Adapters (RecyclerView)، وربط كل شاشة بالـ Backend endpoints المناظرة.

### طبقة الكود (java/com/edfaaly/app/)
```
network/
  ApiClient.java        → إعداد Retrofit + OkHttp (BASE_URL: 10.0.2.2:8080 للمحاكي)
  ApiService.java        → كل الـ endpoints
  TokenManager.java       → تخزين الـ JWT وبيانات الجلسة (SharedPreferences)
  AuthInterceptor.java    → يرفق التوكن تلقائيًا في كل الطلبات المحمية
model/
  Models.java             → كل الـ Request/Response DTOs مطابقة للـ Backend
adapter/
  TransactionAdapter.java → للسجل (وسجل المشوار الحالي أيضًا)
  NotificationAdapter.java
  RatingAdapter.java
rider/   → كل شاشات الراكب (Login, Home, ManualEntry, Payment, PaymentSuccess, History, Feedback)
driver/  → كل شاشات السائق (Login, Home, TripStart, TripActive, Notifications, History, Ratings, Wallet)
```

### أهم تدفق: الدفع اليدوي والمشوار
1. الراكب في `RiderHomeActivity` يختار "امسح QR" أو يروح لـ `RiderManualEntryActivity`
2. في الإدخال اليدوي بيكتب كود السائق القصير أو رقم اللوحة → بينادي `/api/payment/resolve-driver`
3. لو السائق ليه مشوار نشط (`activeTripId` مش null)، العملية هتتحسب عليه تلقائيًا من غير أي تدخل من الراكب
4. `RiderPaymentActivity` بتاخد بيانات السائق وتنفّذ الدفع عبر `/api/payment/pay`
5. بعد النجاح، انتقال تلقائي بعد ثانيتين لشاشة `RiderFeedbackActivity`
6. من ناحية السائق: `DriverTripStartActivity` لبدء مشوار، و`DriverTripActiveActivity` بتعمل Polling كل 10 ثواني لتحديث الإجمالي وسجل المدفوعات، وزر "إنهاء المشوار" بينادي `/api/trips/end`

## طريقة الاستخدام في Android Studio

1. افتح Android Studio → أنشئ مشروع جديد (Empty Views Activity) بلغة **Java**، باسم الـ package `com.edfaaly.app`.
2. انسخ محتوى `app/` بالكامل (res + java + build.gradle) فوق مشروعك.
3. تأكد إن `BASE_URL` في `ApiClient.java` بيشاور على السيرفر الصح (المحاكي: `10.0.2.2`، موبايل حقيقي: IP الشبكة أو الدومين).
4. شغّل الـ Backend الأول (الملف التاني)، وبعدين شغّل تطبيق الأندرويد.

## نواقص لازم تتضاف بعدين (مش جزء من منطق العمل الأساسي)

- **خط Cairo**: نزّل ملفات .ttf من https://fonts.google.com/specimen/Cairo وحطها في `res/font/`، وعدّل `android:fontFamily` في `styles.xml`.
- **قراءة/توليد QR الفعلي**: فعّل مكتبة `com.journeyapps:zxing-android-embedded` (موجودة كتعليق جاهز في `build.gradle`) بدل الـ Placeholder الرمادي، واستخدمها في `RiderHomeActivity` (قراءة) و`DriverHomeActivity` (توليد من قيمة `qrValue` الجاية من `/api/driver/qrcode`).
- **Push Notifications فعلية**: الإشعارات حاليًا بتتخزن وتتقرا من الـ API بس (Polling)، لازم Firebase Cloud Messaging عشان توصل فورًا للموبايل حتى لو التطبيق مقفول.
- **تحديث لحظي حقيقي لشاشة المشوار**: حاليًا بتحدّث كل 10 ثواني (Polling) — لو عايز فوري أكتر، استخدم WebSocket أو Firebase Realtime Database.
- **تسجيل حساب فعلي**: زرار "إنشاء حساب جديد" حاليًا Toast تجريبي بس — سهل تحوله لشاشة فيها نفس حقول `RegisterRequest` وتنادي `/api/auth/register`.
