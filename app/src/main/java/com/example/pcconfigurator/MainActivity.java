package com.example.pcconfigurator;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.RippleDrawable;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.InputMethodManager;
import android.content.Context;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;
import android.widget.Toast;

public class MainActivity extends Activity {
    private static final int BG = Color.rgb(240, 243, 248);
    private static final int INK = Color.rgb(24, 35, 57);
    private static final int MUTED = Color.rgb(83, 98, 122);
    private static final int BLUE = Color.rgb(52, 77, 145);
    private static final int PALE = Color.rgb(223, 229, 239);
    private DatabaseHelper db;
    private LinearLayout page;
    private Component cpu, gpu;
    private String screen = "home", cpuBrand = "Intel", gpuBrand = "NVIDIA";
    private String query = "";
    private boolean descending;
    private long selectedBuild;

    @Override
    public void onCreate(Bundle state) {
        super.onCreate(state);
        db = new DatabaseHelper(this);
        if (state != null) {
            cpu = db.component(state.getLong("cpu"));
            gpu = db.component(state.getLong("gpu"));
            screen = state.getString("screen", "home");
            cpuBrand = state.getString("cpuBrand", "Intel");
            gpuBrand = state.getString("gpuBrand", "NVIDIA");
            query = state.getString("query", "");
            descending = state.getBoolean("descending");
            selectedBuild = state.getLong("build");
        }
        render();
    }

    @Override
    protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        out.putLong("cpu", cpu == null ? 0 : cpu.id);
        out.putLong("gpu", gpu == null ? 0 : gpu.id);
        out.putString("screen", screen);
        out.putString("cpuBrand", cpuBrand);
        out.putString("gpuBrand", gpuBrand);
        out.putString("query", query);
        out.putBoolean("descending", descending);
        out.putLong("build", selectedBuild);
    }

    @Override
    protected void onDestroy() {
        db.close();
        super.onDestroy();
    }

    private int dp(int n) { return Math.round(n * getResources().getDisplayMetrics().density); }

    private GradientDrawable shape(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setCornerRadius(dp(12));
        return d;
    }

    private RippleDrawable ripple(int color) {
        return new RippleDrawable(ColorStateList.valueOf(0x22000000), shape(color), null);
    }

    private TextView text(String value, int size, int color, boolean bold) {
        TextView t = new TextView(this);
        t.setText(value);
        t.setTextSize(size);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT, Typeface.BOLD);
        return t;
    }

    private LinearLayout column() {
        LinearLayout l = new LinearLayout(this);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    private void add(LinearLayout parent, View child) {
        LinearLayout.LayoutParams p = new LinearLayout.LayoutParams(-1, -2);
        p.bottomMargin = dp(10);
        parent.addView(child, p);
    }

    private LinearLayout card() {
        LinearLayout c = column();
        c.setBackground(shape(Color.WHITE));
        c.setPadding(dp(16), dp(14), dp(16), dp(14));
        return c;
    }

    private Button button(String label, boolean primary, Runnable action) {
        Button b = new Button(this);
        b.setText(label);
        b.setAllCaps(false);
        b.setTextSize(15);
        b.setTextColor(primary ? Color.WHITE : BLUE);
        b.setBackground(ripple(primary ? BLUE : PALE));
        b.setMinHeight(dp(48));
        b.setPadding(dp(12), dp(8), dp(12), dp(8));
        b.setOnClickListener(v -> action.run());
        return b;
    }

    private void hideKeyboard() {
        View v = getCurrentFocus();
        if (v != null) ((InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE)).hideSoftInputFromWindow(v.getWindowToken(), 0);
    }

    private void go(String next) {
        hideKeyboard();
        screen = next;
        query = "";
        descending = false;
        render();
    }

    private void layout(String title, String subtitle, boolean back) {
        ScrollView scroll = new ScrollView(this);
        scroll.setFillViewport(true);
        scroll.setBackgroundColor(BG);
        page = column();
        page.setPadding(dp(20), dp(20), dp(20), dp(24));
        page.setFocusableInTouchMode(true);
        scroll.addView(page, new ScrollView.LayoutParams(-1, -2));
        setContentView(scroll);
        page.requestFocus();
        if (back) add(page, button("‹  Назад", false, this::onBackPressed));
        add(page, text(title, 28, INK, true));
        add(page, text(subtitle, 15, MUTED, false));
    }

    private void render() {
        switch (screen) {
            case "cpu": catalog(true); break;
            case "gpu": catalog(false); break;
            case "result": if (cpu != null && gpu != null) result(); else { screen = "home"; home(); } break;
            case "saved": saved(); break;
            case "detail": detail(); break;
            default: home();
        }
    }

    private String name(Component c) {
        return c.type.equals("CPU") ? c.brand + " " + c.name : c.name;
    }

    private void field(LinearLayout parent, String label, String value) {
        add(parent, text(label, 13, MUTED, false));
        add(parent, text(value, 17, INK, true));
    }

    private void choice(String label, Component item, Runnable action) {
        LinearLayout c = card();
        field(c, label, item == null ? "Выбрать  ›" : name(item) + "  ›");
        if (item != null) c.addView(text(item.watts + " Вт", 14, MUTED, false));
        c.setBackground(ripple(Color.WHITE));
        c.setOnClickListener(v -> action.run());
        add(page, c);
    }

    private void home() {
        layout("PC Configurator", "Выберите процессор и видеокарту", false);
        choice("Процессор", cpu, () -> go("cpu"));
        choice("Видеокарта", gpu, () -> go("gpu"));
        add(page, button("Рассчитать мощность", true, () -> {
            if (cpu == null || gpu == null) toast("Сначала выберите процессор и видеокарту");
            else go("result");
        }));
        add(page, button("▣  Сохранённые сборки", false, () -> go("saved")));
        add(page, button("Сбросить выбор", false, () -> { cpu = null; gpu = null; home(); }));
    }

    private void catalog(boolean isCpu) {
        layout(isCpu ? "Выбор CPU" : "Выбор GPU", "Выберите производителя и модель", true);
        String first = isCpu ? "Intel" : "NVIDIA";
        String second = isCpu ? "AMD" : "Radeon";
        LinearLayout brands = new LinearLayout(this);
        LinearLayout list = column();
        EditText search = new EditText(this);
        search.setSingleLine(true);
        search.setTextSize(16);
        search.setTextColor(INK);
        search.setHintTextColor(MUTED);
        search.setHint(isCpu ? "Поиск процессора" : "Поиск видеокарты");
        search.setBackground(shape(Color.WHITE));
        search.setPadding(dp(14), dp(12), dp(14), dp(12));
        search.setText(query);
        Button sort = button(descending ? "Мощность: по убыванию ↓" : "Мощность: по возрастанию ↑", false, () -> {});
        Runnable refresh = () -> {
            list.removeAllViews();
            String brand = isCpu ? cpuBrand : gpuBrand;
            for (Component item : db.catalog(isCpu ? "CPU" : "GPU", brand, query, descending)) {
                LinearLayout c = card();
                add(c, text(name(item), 17, INK, true));
                c.addView(text(item.watts + " Вт", 14, MUTED, false));
                c.setBackground(ripple(Color.WHITE));
                c.setOnClickListener(v -> {
                    if (isCpu) cpu = item; else gpu = item;
                    go(cpu != null && gpu != null ? "result" : "home");
                });
                add(list, c);
            }
            if (list.getChildCount() == 0) add(list, text("Ничего не найдено", 16, MUTED, false));
        };
        for (String brand : new String[]{first, second}) {
            Button tab = button(brand, brand.equals(isCpu ? cpuBrand : gpuBrand), () -> {
                if (isCpu) cpuBrand = brand; else gpuBrand = brand;
                hideKeyboard();
                catalog(isCpu);
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, -2, 1);
            lp.setMargins(0, 0, dp(4), 0);
            brands.addView(tab, lp);
        }
        sort.setOnClickListener(v -> {
            descending = !descending;
            sort.setText(descending ? "Мощность: по убыванию ↓" : "Мощность: по возрастанию ↑");
            refresh.run();
        });
        search.addTextChangedListener(new TextWatcher() {
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            public void onTextChanged(CharSequence s, int start, int before, int count) { query = s.toString(); refresh.run(); }
            public void afterTextChanged(Editable s) {}
        });
        add(page, brands);
        add(page, search);
        add(page, sort);
        add(page, list);
        refresh.run();
    }

    private void summary(Component a, Component b, int psu) {
        LinearLayout parts = card();
        field(parts, "Процессор", name(a) + " · " + a.watts + " Вт");
        field(parts, "Видеокарта", name(b) + " · " + b.watts + " Вт");
        add(page, parts);
        LinearLayout power = card();
        power.setGravity(Gravity.CENTER_HORIZONTAL);
        add(power, text("⚡ Рекомендуемый блок питания", 16, MUTED, false));
        TextView watts = text(psu + " Вт", 40, BLUE, true);
        watts.setGravity(Gravity.CENTER);
        add(power, watts);
        add(power, text("Расчётная нагрузка: " + PowerCalculator.load(a.watts, b.watts) + " Вт", 15, MUTED, false));
        add(power, text("75 Вт на остальные детали, запас 25%, не ниже минимума производителя GPU.", 14, MUTED, false));
        add(page, power);
        add(page, text("Ориентировочный расчёт без разгона. Проверьте требования конкретных моделей и разъёмы БП.", 13, MUTED, false));
    }

    private void result() {
        layout("Ваша сборка", "Расчёт мощности блока питания", true);
        int psu = PowerCalculator.recommend(cpu.watts, gpu.watts, gpu.minimum);
        summary(cpu, gpu, psu);
        add(page, button("Сохранить сборку", true, () -> nameDialog("Сохранить сборку", "Новая сборка", value -> {
            selectedBuild = db.save(value, cpu, gpu, psu);
            toast("Сборка сохранена");
            go("detail");
        })));
        add(page, button("Изменить комплектующие", false, () -> go("home")));
    }

    private void saved() {
        layout("Мои сборки", "Сохранённые конфигурации", true);
        for (SavedBuild b : db.builds()) {
            LinearLayout c = card();
            add(c, text(b.name, 19, INK, true));
            add(c, text(name(b.cpu) + " + " + name(b.gpu), 14, MUTED, false));
            c.addView(text(b.psu + " Вт  ›", 18, BLUE, true));
            c.setBackground(ripple(Color.WHITE));
            c.setOnClickListener(v -> { selectedBuild = b.id; go("detail"); });
            add(page, c);
        }
        if (db.builds().isEmpty()) add(page, text("Пока нет сохранённых сборок", 16, MUTED, false));
        add(page, button("На главный экран", false, () -> go("home")));
    }

    private void detail() {
        SavedBuild b = db.build(selectedBuild);
        if (b == null) { go("saved"); return; }
        layout(b.name, "Сохранённая сборка", true);
        summary(b.cpu, b.gpu, b.psu);
        add(page, button("Переименовать", false, () -> nameDialog("Название сборки", b.name, value -> {
            db.rename(b.id, value);
            detail();
        })));
        add(page, button("Использовать для нового расчёта", true, () -> {
            cpu = b.cpu;
            gpu = b.gpu;
            go("home");
        }));
        Button remove = button("Удалить сборку", false, () -> new AlertDialog.Builder(this)
                .setTitle("Удалить сборку?").setMessage(b.name)
                .setNegativeButton("Отмена", null).setPositiveButton("Удалить", (d, w) -> {
                    db.delete(b.id);
                    go("saved");
                }).show());
        remove.setTextColor(Color.rgb(160, 45, 45));
        add(page, remove);
    }

    private interface NameAction { void accept(String value); }

    private void nameDialog(String title, String initial, NameAction action) {
        EditText input = new EditText(this);
        input.setSingleLine(true);
        input.setText(initial);
        input.setSelectAllOnFocus(true);
        LinearLayout wrapper = column();
        wrapper.setPadding(dp(24), dp(8), dp(24), 0);
        wrapper.addView(input, new ViewGroup.LayoutParams(-1, -2));
        AlertDialog dialog = new AlertDialog.Builder(this).setTitle(title).setView(wrapper)
                .setNegativeButton("Отмена", null).setPositiveButton("Сохранить", null).create();
        dialog.setOnShowListener(d -> dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
            String value = input.getText().toString().trim();
            if (value.isEmpty() || value.length() > 60) { input.setError("Введите от 1 до 60 символов"); return; }
            dialog.dismiss();
            action.accept(value);
        }));
        dialog.show();
    }

    private void toast(String value) { Toast.makeText(this, value, Toast.LENGTH_SHORT).show(); }

    @Override
    public void onBackPressed() {
        if (screen.equals("detail")) go("saved");
        else if (!screen.equals("home")) go("home");
        else super.onBackPressed();
    }
}
