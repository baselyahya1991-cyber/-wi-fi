# مساعد Wi-Fi

تطبيق أندرويد أصلي (Native Android) مكتوب بلغة **Kotlin** وواجهة **Jetpack Compose (Material 3)**، مطوّر بواسطة **المبرمج باسل الشرعاوي**.

- **الاسم الرسمي للتطبيق:** `مساعد Wi-Fi`
- **الشعار النصي:** `اتصال أسهل... وتحكم أذكى`
- **معرّف الحزمة (`applicationId`):** `com.baselalsharaawi.netlogin`
- **اللغة الافتراضية:** العربية (`RTL`)

---

## الغرض من التطبيق والخصوصية

يساعد التطبيق المستخدمين على إدارة الاتصال بشبكات الواي فاي وفتح صفحة تسجيل الدخول الشرعية لشبكات وهوت سبوت **MikroTik** عندما لا تظهر صفحة التسجيل تلقائياً أو عند الحاجة للرجوع إليها لاحقاً.

- لا يتجاوز التطبيق أنظمة المصادقة أو الدفع أو قيود الوصول أو كلمات المرور.
- لا يجمع التطبيق أو يحفظ أو يرسل أي أسماء مستخدمين أو كلمات مرور أو أرقام كروت شحن أو بيانات دفع.
- لا يحقن التطبيق أي نصوص برمجية داخل صفحات تسجيل الدخول.
- تبقى جميع الشبكات المحفوظة وتفضيلات التطبيق محلياً على جهاز المستخدم فقط.

---

## الهوية البصرية والشعار

- يتم الاحتفاظ بنسخة أصلية غير معدّلة من الشعار المعتمد داخل `branding/original_logo.png`.
- تم تجهيز أصول أيقونة التطبيق (`ic_launcher_brand_logo.png` و `mipmap-*`) وأيقونة شاشة البداية الطولية (`splash_brand_logo.png`) بصيغة PNG غير مضغوطة تحافظ على التفاصيل المعدنية الأصلية دون إطارات مربعة إضافية.

---

## هيكلية المشروع (Architecture & Packages)

تم تنظيم الشيفرة المصدرية داخل `app/src/main/java/com/example/` (مع الحفاظ على `namespace = "com.example"` و `applicationId = "com.baselalsharaawi.netlogin"`):

| الحزمة (Package) | الوظيفة والمسؤولية |
|---|---|
| `data` | نماذج البيانات الأساسية (`SavedNetwork`, `WifiConnectionState`, `PortalDetectionResult`, `AppError`)، قائمة المزودين الافتراضيين (`ProviderCatalog`)، ومستودع البيانات (`SavedNetworksRepository`). |
| `database` | قاعدة بيانات **Room** المحلية (`NetLoginDatabase`, `SavedNetworkEntity`, `SavedNetworkDao`, `DatabaseMigrations`) لحفظ الشبكات محلياً ودعم الترقيات دون فقدان بيانات المستخدم. |
| `network` | مراقبة حالة الواي فاي (`AndroidNetworkMonitor`)، اكتشاف بوابة الدخول (`CaptivePortalProbe`)، قياس معدل نقل البيانات الفعلي (`TrafficStatsSpeedMonitor`)، وتحديث الشبكات المتاحة (`AndroidWifiScanner`). |
| `portal` | التحقق الصارم من عناوين البوابة (`PortalUrlValidator`)، تحليل إعادة التوجيه (`HtmlRedirectParser`)، وفتح الروابط وإعدادات الواي فاي (`PortalLauncher`). |
| `ui` | واجهات Jetpack Compose: السمة والألوان (`ui/theme`)، المكونات التفاعلية الهادئة والحوار الترحيبي (`ui/components/TactileInteractions.kt`, `WelcomeDialog.kt`)، البداية (`ui/splash`)، الرئيسية (`ui/home`)، الإدخال اليدوي (`ui/manual`)، الشبكات المحفوظة (`ui/saved`)، وعارض صفحة الدخول (`ui/webview`). |
| `settings` | شاشة الإعدادات (`SettingsScreen`) التي تعرض معلومات التطبيق، إعادة عرض رسالة الترحيب، قسم "تواصل معنا" عبر فيسبوك، وبيان الخصوصية. |
| `navigation` | مسارات التنقل (`Routes`) ومضيف التنقل (`NetLoginNavHost`) مع انتقالات RTL سلسة. |
| `utils` | تفضيلات التطبيق المحلية (`SharedAppPreferences`)، إطلاق تطبيق فيسبوك/المتصفح لقسم التواصل (`ContactLauncher`)، وتحويل الأخطاء إلى رسائل عربية واضحة (`ErrorMessages`). |

---

## الأذونات المستخدمة ولماذا

- `INTERNET` و `ACCESS_NETWORK_STATE` و `ACCESS_WIFI_STATE`: لفحص حالة الواي فاي وقياس معدل تدفق البيانات الفعلي واكتشاف بوابة الدخول.
- `CHANGE_WIFI_STATE`: لتنفيذ طلب المستخدم اليدوي عند الضغط على زر **تحديث الشبكات** عبر `WifiManager.startScan()`.
- `ACCESS_FINE_LOCATION` (و `ACCESS_COARSE_LOCATION` على أندرويد 9 فأقل فقط): يُطلب عند الحاجة فقط (on-demand) أثناء الضغط على **تحديث الشبكات** بسبب متطلبات نظام أندرويد لإرجاع نتائج فحص الواي فاي القريبة.

---

## تعليمات البناء والاختبار

1. تأكد من توفر **JDK 17** و **Android SDK**.
2. لتشغيل اختبارات الوحدة (JVM Unit Tests):
   ```bash
   ./gradlew :app:testDebugUnitTest --tests "com.example.data.*" --tests "com.example.network.*" --tests "com.example.portal.*" --tests "com.example.ui.*" --tests "com.example.utils.*" --tests "com.example.ExampleUnitTest"
   ```
3. لبناء ملف التثبيت `Debug APK`:
   ```bash
   ./gradlew :app:assembleDebug
   ```
   سيتم إنشاء الملف في: `app/build/outputs/apk/debug/app-debug.apk`
