package com.muarrib.phone;

import android.app.Activity;
import android.os.Build;
import android.os.Bundle;
import android.content.Intent;
import android.provider.Settings;
import android.content.pm.PackageManager;
import android.content.res.Configuration;
import android.widget.*;
import android.view.Gravity;
import android.graphics.Typeface;
import java.util.Locale;

public class MainActivity extends Activity {
    private LinearLayout root;
    private TextView report;

    @Override public void onCreate(Bundle state) {
        super.onCreate(state);
        buildUi();
        refreshReport();
    }

    private TextView text(String value, int size, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(0xFF183047);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        t.setGravity(Gravity.RIGHT);
        t.setPadding(0, 10, 0, 10);
        return t;
    }

    private void buildUi() {
        ScrollView scroll = new ScrollView(this);
        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(36, 36, 36, 36);
        root.setBackgroundColor(0xFFF0F4F8);
        scroll.addView(root);

        TextView title = text("مُعرّب الهاتف", 28, true);
        title.setTextColor(0xFF12527C);
        root.addView(title);
        root.addView(text("أداة فحص حقيقية لجهاز أندرويد ومحاولة الوصول إلى خيارات اللغة المتاحة.", 16, false));

        report = text("", 15, false);
        report.setBackgroundColor(0xFFFFFFFF);
        report.setPadding(22, 22, 22, 22);
        root.addView(report);

        Button refresh = new Button(this);
        refresh.setText("إعادة فحص الجهاز");
        refresh.setOnClickListener(v -> refreshReport());
        root.addView(refresh);

        Button languageSettings = new Button(this);
        languageSettings.setText("فتح إعدادات اللغة في الهاتف");
        languageSettings.setOnClickListener(v -> openLanguageSettings());
        root.addView(languageSettings);

        Button appSettings = new Button(this);
        appSettings.setText("إعدادات لغة التطبيقات (إن كانت مدعومة)");
        appSettings.setOnClickListener(v -> openAppLanguageSettings());
        root.addView(appSettings);

        root.addView(text("معلومة مهمة", 20, true));
        root.addView(text("هذا التطبيق يفحص الجهاز ويفتح إعدادات أندرويد الرسمية. تطبيق عادي لا يملك صلاحية تغيير لغة النظام أو إضافة ملفات ترجمة النظام من تلقاء نفسه. إذا كانت العربية غير موجودة في ملفات الروم، فستحتاج حزمة نظام متوافقة وصلاحيات تثبيت نظامية؛ لا توجد طريقة آمنة لتجاوز ذلك بزر داخل التطبيق.", 15, false));
        root.addView(text("لا تضغط على تثبيت روم أو فتح محمّل الإقلاع قبل أخذ نسخة احتياطية والتأكد من رقم البناء الدقيق.", 14, true));
        setContentView(scroll);
    }

    private void refreshReport() {
        Locale current = Locale.getDefault();
        Configuration cfg = getResources().getConfiguration();
        StringBuilder s = new StringBuilder();
        s.append("تقرير الجهاز\n\n");
        s.append("الشركة المصنّعة: ").append(Build.MANUFACTURER).append("\n");
        s.append("الشركة/العلامة: ").append(Build.BRAND).append("\n");
        s.append("الموديل: ").append(Build.MODEL).append("\n");
        s.append("اسم الجهاز: ").append(Build.DEVICE).append("\n");
        s.append("إصدار أندرويد: ").append(Build.VERSION.RELEASE).append("\n");
        s.append("مستوى API: ").append(Build.VERSION.SDK_INT).append("\n");
        s.append("رقم البناء: ").append(Build.DISPLAY).append("\n");
        s.append("اللغة الحالية: ").append(current.toLanguageTag()).append("\n\n");
        s.append("العربية في قائمة موارد التطبيق الحالي: ").append(hasArabicResources() ? "نعم" : "لا").append("\n");
        s.append("ملاحظة: وجود العربية في قائمة لغات Java لا يثبت أن واجهة النظام تحتوي ملفات ترجمة عربية.");
        report.setText(s.toString());
    }

    private boolean hasArabicResources() {
        try {
            String[] locales = getAssets().getLocales();
            for (String l : locales) if (l != null && (l.equalsIgnoreCase("ar") || l.startsWith("ar_") || l.startsWith("ar-"))) return true;
        } catch (Exception ignored) {}
        return false;
    }

    private void openLanguageSettings() {
        try {
            startActivity(new Intent(Settings.ACTION_LOCALE_SETTINGS));
        } catch (Exception e) {
            try { startActivity(new Intent(Settings.ACTION_SETTINGS)); }
            catch (Exception ignored) { Toast.makeText(this, "تعذر فتح الإعدادات", Toast.LENGTH_LONG).show(); }
        }
    }

    private void openAppLanguageSettings() {
        if (Build.VERSION.SDK_INT >= 33) {
            try { startActivity(new Intent(Settings.ACTION_APP_LOCALE_SETTINGS).setData(android.net.Uri.parse("package:" + getPackageName()))); }
            catch (Exception e) { openLanguageSettings(); }
        } else {
            Toast.makeText(this, "ميزة لغة كل تطبيق على حدة غير متاحة في هذا الإصدار. سنفتح إعدادات اللغة العامة.", Toast.LENGTH_LONG).show();
            openLanguageSettings();
        }
    }
}
