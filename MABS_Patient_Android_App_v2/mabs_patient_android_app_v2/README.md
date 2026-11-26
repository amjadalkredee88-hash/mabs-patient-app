# تطبيق المريض لنظام حجز المواعيد الطبية (Android - Kotlin + Jetpack Compose)

مشروع أندرويد أصلي (**Native Android App**) مبني باستخدام **Kotlin** و**Jetpack Compose** مع دعم كامل للغة العربية واتجاه العرض من اليمين إلى اليسار (**RTL**)، ويتصل بالواجهة الخلفية (`FastAPI Backend`) عبر `http://10.0.2.2:8000/api/v1` لمحاكي أندرويد مع وضع محاكاة تلقائي (`Offline Demo Fallback`) لتجربة الشاشات فوراً.

يتضمن هذا الإصدار أيضاً ملف سير العمل الجاهز لبناء ملف `APK` تلقائياً عبر **GitHub Actions** في المسار `.github/workflows/build.yml`.
