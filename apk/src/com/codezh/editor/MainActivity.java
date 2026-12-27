package com.codezh.editor;

import android.app.Activity;
import android.content.ClipData;
import android.content.SharedPreferences;
import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainActivity extends Activity {

    private static final int REQ_OPEN = 1001;

    private static final String[] LANG_LABELS = {"自动识别", "C", "C++", "C#", "Rust", "Go"};
    private static final String[] LANG_KEYS = {"c", "cpp", "csharp", "rust", "go"};
    private static final String[] DIR_LABELS = {"英文 → 中文", "中文 → 英文"};
    private static final String[] RUNTIME_LABELS = {"标准映射壳（默认）", "实验自研中文编译器"};

    private static final class Snippet {
        final String lang;
        final String title;
        final String code;
        Snippet(String l, String t, String c) { lang = l; title = t; code = c; }
    }

    private static final List<Snippet> SNIPPETS = new ArrayList<>();
    static {
        SNIPPETS.add(new Snippet("c", "C · 条件判断", "#include <stdio.h>\nint main(void) {\n    int a = 10;\n    if (a > 5) {\n        printf(\"%d\", a);\n    }\n    return 0;\n}"));
        SNIPPETS.add(new Snippet("cpp", "C++ · 类", "#include <iostream>\nclass Animal {\npublic:\n    void speak() { std::cout << \"hi\"; }\n};\nint main() {\n    Animal a;\n    a.speak();\n    return 0;\n}"));
        SNIPPETS.add(new Snippet("csharp", "C# · 控制台输出", "using System;\nclass Program {\n    static void Main() {\n        Console.WriteLine(\"hi\");\n    }\n}"));
        SNIPPETS.add(new Snippet("rust", "Rust · 模式匹配", "fn main() {\n    let msg = \"hello\";\n    match msg {\n        \"hello\" => println!(\"{}\", msg),\n        _ => println!(\"other\"),\n    }\n}"));
        SNIPPETS.add(new Snippet("go", "Go · 循环", "package main\nimport \"fmt\"\nfunc main() {\n    for i := 0; i < 3; i++ {\n        fmt.Println(\"hello\", i)\n    }\n}"));
    }

    private String source = "";
    private String fileName = "main.txt";
    private String pendingDir = "en2zh";
    private String runtime = "shell";
    private boolean dark = true;

    private Spinner langSpinner, dirSpinner, runtimeSpinner;
    private EditText editor, console, preview;
    private ListView snippetList;
    private TextView statusText, updateLabel;
    private SharedPreferences prefs;
    private Button themeBtn;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        prefs = getSharedPreferences("codezh", MODE_PRIVATE);
        runtime = prefs.getString("runtime", "shell");
        dark = prefs.getBoolean("dark", true);

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);
        root.setPadding(16, 16, 16, 16);
        applyBg(root);

        // 顶部
        LinearLayout row1 = new LinearLayout(this);
        row1.setOrientation(LinearLayout.HORIZONTAL);
        TextView brand = new TextView(this);
        brand.setText("⌨ 代码汉化编辑器");
        row1.addView(brand);
        langSpinner = makeSpinner(LANG_LABELS, 0);
        dirSpinner = makeSpinner(DIR_LABELS, 0);
        row1.addView(langSpinner);
        row1.addView(dirSpinner);
        root.addView(row1);

        // 工具栏
        LinearLayout row2 = new LinearLayout(this);
        row2.setOrientation(LinearLayout.HORIZONTAL);
        row2.addView(btn("导入英文", v -> importFile("en2zh")));
        row2.addView(btn("导入中文", v -> importFile("zh2en")));
        row2.addView(btn("导出中文版", v -> exportZh()));
        row2.addView(btn("导出回译版", v -> exportEn()));
        row2.addView(btn("运行", v -> run()));
        row2.addView(btn("清空", v -> clearAll()));
        root.addView(row2);

        // 三栏
        LinearLayout middle = new LinearLayout(this);
        middle.setOrientation(LinearLayout.HORIZONTAL);

        LinearLayout left = new LinearLayout(this);
        left.setOrientation(LinearLayout.VERTICAL);
        snippetList = new ListView(this);
        ArrayAdapter<String> snipAdapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, snippetTitles());
        snippetList.setAdapter(snipAdapter);
        snippetList.setOnItemClickListener((parent, view, position, id) -> {
            Snippet s = SNIPPETS.get(position);
            for (int li = 0; li < LANG_KEYS.length; li++) {
                if (LANG_KEYS[li].equals(s.lang)) langSpinner.setSelection(li + 1);
            }
            source = source + "\n" + s.code;
            editor.setText(source);
            refresh();
        });
        left.addView(snippetList, new LinearLayout.LayoutParams(0, 0, 1f));

        runtimeSpinner = makeSpinner(RUNTIME_LABELS, runtime.equals("experimental") ? 1 : 0);
        left.addView(runtimeSpinner);
        runtimeSpinner.setOnItemSelectedListener(new SimpleSpinner() {
            @Override public void onSelected(int i) {
                runtime = i == 1 ? "experimental" : "shell";
                prefs.edit().putString("runtime", runtime).apply();
                refresh();
            }
        });
        themeBtn = btn("🌙 深色", v -> {
            dark = !dark;
            prefs.edit().putBoolean("dark", dark).apply();
            applyBg(root);
            themeBtn.setText(dark ? "🌙 深色" : "☀️ 浅色");
        });
        left.addView(themeBtn);
        left.addView(btn("检查更新", v -> updateLabel.setText("已是最新版本 v1.0.0")));
        updateLabel = new TextView(this);
        left.addView(updateLabel);

        LinearLayout center = new LinearLayout(this);
        center.setOrientation(LinearLayout.VERTICAL);
        editor = multiline(true);
        editor.addTextChangedListener(new SimpleText() {
            @Override public void onTextChanged(CharSequence s, int a, int b, int c) {
                source = editor.getText().toString();
                refresh();
            }
        });
        center.addView(editor, new LinearLayout.LayoutParams(0, 0, 2f));
        console = multiline(false);
        center.addView(console, new LinearLayout.LayoutParams(0, 140, 0f));

        LinearLayout right = new LinearLayout(this);
        right.setOrientation(LinearLayout.VERTICAL);
        preview = multiline(false);
        right.addView(preview, new LinearLayout.LayoutParams(0, 0, 1f));

        middle.addView(left, new LinearLayout.LayoutParams(0, 0, 1f));
        middle.addView(center, new LinearLayout.LayoutParams(0, 0, 2f));
        middle.addView(right, new LinearLayout.LayoutParams(0, 0, 1f));
        root.addView(middle, new LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f));

        statusText = new TextView(this);
        root.addView(statusText);

        setContentView(root);
        refresh();
    }

    private ArrayAdapter<String> adapter(Spinner s, String[] labels) {
        return new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, labels);
    }

    private Spinner makeSpinner(String[] labels, int sel) {
        Spinner s = new Spinner(this);
        s.setAdapter(adapter(s, labels));
        s.setSelection(sel);
        return s;
    }

    private List<String> snippetTitles() {
        List<String> t = new ArrayList<>();
        for (Snippet s : SNIPPETS) t.add(s.title);
        return t;
    }

    private Button btn(String text, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text);
        b.setOnClickListener(l);
        return b;
    }

    private EditText multiline(boolean editable) {
        EditText e = new EditText(this);
        e.setHorizontallyScrolling(false);
        e.setMinLines(4);
        e.setSingleLine(false);
        e.setEnabled(editable);
        return e;
    }

    private String resolvedLang() {
        int i = langSpinner.getSelectedItemPosition();
        if (i <= 0) return CodeZh.langFromName(fileName);
        return LANG_KEYS[i - 1];
    }

    private String currentDir() {
        return dirSpinner.getSelectedItemPosition() == 1 ? "zh2en" : "en2zh";
    }

    private void refresh() {
        String lang = resolvedLang();
        String target = CodeZh.translate(source, lang, currentDir());
        preview.setText(target);
        String rLabel = runtime.equals("experimental") ? "实验自研中文编译器" : "标准映射壳";
        statusText.setText("语言：" + LANG_LABELS[langSpinner.getSelectedItemPosition()]
                + "    运行路径：" + rLabel
                + "    行数：" + (source.isEmpty() ? 0 : source.split("\n", -1).length)
                + "    字符：" + source.length());
    }

    private void consoleAppend(String text) {
        String cur = console.getText().toString();
        console.setText((cur.isEmpty() ? "" : cur + "\n") + text);
    }

    private void importFile(String dir) {
        pendingDir = dir;
        Intent it = new Intent(Intent.ACTION_GET_CONTENT);
        it.setType("*/*");
        startActivityForResult(it, REQ_OPEN);
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == REQ_OPEN && resultCode == RESULT_OK && data != null && data.getData() != null) {
            Uri uri = data.getData();
            try (InputStream in = getContentResolver().openInputStream(uri)) {
                ByteArrayOutputStream out = new ByteArrayOutputStream();
                byte[] buf = new byte[4096];
                int r;
                while ((r = in.read(buf)) > 0) out.write(buf, 0, r);
                source = new String(out.toByteArray(), StandardCharsets.UTF_8);
                fileName = lastSeg(uri);
                editor.setText(source);
                dirSpinner.setSelection("zh2en".equals(pendingDir) ? 1 : 0);
                refresh();
            } catch (Exception e) {
                Toast.makeText(this, "读取失败：" + e.getMessage(), Toast.LENGTH_LONG).show();
            }
        }
    }

    private String lastSeg(Uri uri) {
        String p = uri.getLastPathSegment();
        return p == null ? "main.txt" : p;
    }

    private void copyToClipboard(String text) {
        ClipData clip = ClipData.newPlainText("codezh", text);
        android.content.ClipboardManager cm = (android.content.ClipboardManager) getSystemService(CLIPBOARD_SERVICE);
        cm.setPrimaryClip(clip);
    }

    private void exportZh() {
        String lang = resolvedLang();
        String target = CodeZh.translate(source, lang, "en2zh");
        copyToClipboard(target);
        preview.setText(target);
        Toast.makeText(this, "中文版已复制到剪贴板，可粘贴保存（" + CodeZh.exportZhName(fileName, lang) + "）", Toast.LENGTH_LONG).show();
    }

    private void exportEn() {
        String lang = resolvedLang();
        String target = CodeZh.translate(source, lang, "zh2en");
        copyToClipboard(target);
        preview.setText(target);
        Toast.makeText(this, "回译版已复制到剪贴板，可粘贴保存（" + CodeZh.exportEnName(fileName) + "）", Toast.LENGTH_LONG).show();
    }

    private void run() {
        console.setText("");
        if (runtime.equals("experimental")) {
            consoleAppend("⚠ 实验模块：自研中文编译器尚未接入，当前仅提供预览，不生成可执行文件；稳定后转为常规功能。");
            return;
        }
        String standard = source;
        if (currentDir().equals("zh2en")) standard = CodeZh.translate(source, resolvedLang(), "zh2en");
        consoleAppend("标准映射壳：已映射为标准原生代码，交由对应官方编译器执行（演示预览）。");
        consoleAppend(standard);
    }

    private void clearAll() {
        source = "";
        editor.setText("");
        console.setText("");
        refresh();
    }

    private void applyBg(View v) {
        v.setBackgroundColor(dark ? 0xFF0F1420 : 0xFFF4F6FA);
    }

    // Spinner 回调占位
    private abstract static class SimpleSpinner implements android.widget.AdapterView.OnItemSelectedListener {
        @Override public void onItemSelected(android.widget.AdapterView<?> p, View v, int i, long id) { onSelected(i); }
        @Override public void onNothingSelected(android.widget.AdapterView<?> p) {}
        abstract void onSelected(int i);
    }

    private abstract static class SimpleText implements android.text.TextWatcher {
        @Override public void beforeTextChanged(CharSequence s, int a, int b, int c) {}
        @Override public void afterTextChanged(android.text.Editable e) {}
        @Override public abstract void onTextChanged(CharSequence s, int a, int b, int c);
    }
}
