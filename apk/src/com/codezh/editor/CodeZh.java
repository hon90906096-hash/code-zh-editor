package com.codezh.editor;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** 汉化引擎（原生 Java 实现，无 WebView / 无 HTML）。 */
public final class CodeZh {

    private CodeZh() {}

    private static final Map<String, String> COMMON = new HashMap<>();
    private static final Map<String, Map<String, String>> LANG_MAPS = new HashMap<>();
    private static final Map<String, String> EXT_MAP = new HashMap<>();
    private static final Map<String, String> LANG_CN_TAG = new HashMap<>();
    private static final Map<String, String> TAG_TO_LANG = new HashMap<>();

    static {
        String[][] common = {
            {"int", "整数"}, {"char", "字符"}, {"double", "双精度"}, {"float", "单精度"},
            {"void", "无"}, {"bool", "布尔"}, {"boolean", "布尔"}, {"true", "真"}, {"false", "假"},
            {"if", "如果"}, {"else", "否则"}, {"for", "对于"}, {"while", "当"}, {"do", "执行"},
            {"switch", "分支"}, {"case", "情况"}, {"default", "默认"}, {"break", "跳出"},
            {"continue", "继续"}, {"return", "返回"}, {"struct", "结构体"}, {"class", "类"},
            {"enum", "枚举"}, {"const", "常量"}, {"static", "静态"}, {"public", "公有"},
            {"private", "私有"}, {"protected", "保护"}, {"new", "新建"}, {"delete", "删除"},
            {"null", "空"}, {"nil", "空"}, {"this", "本对象"}, {"sizeof", "字节大小"},
            {"typedef", "类型别名"}, {"template", "模板"}, {"namespace", "命名空间"},
            {"using", "引入"}, {"virtual", "虚"}, {"override", "重写"}, {"readonly", "只读"},
            {"var", "变量"}, {"string", "字符串"}, {"object", "对象"}, {"interface", "接口"},
            {"type", "类型"}, {"map", "映射"}, {"main", "主函数"},
        };
        for (String[] p : common) COMMON.put(p[0], p[1]);

        put("c", new String[][]{
            {"include", "包含"}, {"define", "定义"}, {"defined", "已定义"}, {"undef", "取消定义"},
            {"ifdef", "如果已定义"}, {"ifndef", "如果未定义"}, {"endif", "结束条件"},
            {"extern", "外部"}, {"register", "寄存器"}, {"union", "联合体"}, {"goto", "跳转"},
            {"unsigned", "无符号"}, {"signed", "有符号"}, {"long", "长"}, {"short", "短"},
            {"volatile", "易变"}, {"auto", "自动类型"}, {"stdio", "标准输入输出"},
            {"printf", "格式化输出"}, {"scanf", "格式化输入"}, {"malloc", "申请内存"},
            {"free", "释放内存"}, {"size_t", "长度整数"},
        });
        put("cpp", new String[][]{
            {"include", "包含"}, {"define", "定义"}, {"defined", "已定义"}, {"undef", "取消定义"},
            {"auto", "自动类型"}, {"typename", "类型名"}, {"volatile", "易变"}, {"unsigned", "无符号"},
            {"signed", "有符号"}, {"long", "长"}, {"short", "短"}, {"extern", "外部"},
            {"union", "联合体"}, {"goto", "跳转"}, {"friend", "友元"}, {"inline", "内联"},
            {"explicit", "显式"}, {"mutable", "可变"}, {"operator", "运算符"}, {"try", "尝试"},
            {"catch", "捕获"}, {"throw", "抛出"}, {"noexcept", "不抛异常"}, {"nullptr", "空指针"},
            {"constexpr", "常量表达式"}, {"std", "标准库"}, {"cout", "标准输出"}, {"cin", "标准输入"},
            {"endl", "换行"}, {"vector", "动态数组"}, {"pair", "键值对"}, {"string", "字符串"},
            {"map", "映射"}, {"unordered_map", "散列映射"}, {"set", "集合"}, {"stack", "栈"},
            {"queue", "队列"}, {"shared_ptr", "共享指针"}, {"unique_ptr", "独占指针"},
        });
        put("csharp", new String[][]{
            {"async", "异步"}, {"await", "等待"}, {"sealed", "密封"}, {"abstract", "抽象"},
            {"event", "事件"}, {"delegate", "委托"}, {"foreach", "逐个"}, {"in", "于"},
            {"out", "输出"}, {"ref", "引用"}, {"is", "是"}, {"as", "转为"}, {"base", "基类"},
            {"get", "取值"}, {"set", "赋值"}, {"value", "值"}, {"dynamic", "动态"}, {"Task", "任务"},
            {"List", "列表"}, {"Dictionary", "字典"}, {"Console", "控制台"}, {"WriteLine", "输出一行"},
            {"Write", "输出"}, {"ReadLine", "读取一行"}, {"bool", "布尔"}, {"void", "无"},
        });
        put("rust", new String[][]{
            {"fn", "函数"}, {"let", "绑定"}, {"mut", "可变"}, {"pub", "公开"}, {"impl", "实现"},
            {"trait", "特征"}, {"match", "匹配"}, {"loop", "循环"}, {"mod", "模块"}, {"type", "类型"},
            {"where", "约束"}, {"ref", "借用"}, {"Self", "本类型"}, {"self", "本对象"}, {"Some", "有值"},
            {"None", "无值"}, {"Ok", "成功"}, {"Err", "错误"}, {"Option", "可选"}, {"Result", "结果"},
            {"Vec", "动态数组"}, {"String", "字符串"}, {"str", "字符串切片"}, {"Box", "装箱"},
            {"i32", "三十二位整数"}, {"i64", "六十四位整数"}, {"u32", "无符号三十二位整数"},
            {"u64", "无符号六十四位整数"}, {"usize", "长度整数"}, {"isize", "有符号长度整数"},
            {"println", "打印"}, {"print", "不换行打印"}, {"vec", "数组宏"},
        });
        put("go", new String[][]{
            {"package", "包"}, {"import", "引入"}, {"func", "函数"}, {"var", "变量"}, {"const", "常量"},
            {"type", "类型"}, {"struct", "结构体"}, {"interface", "接口"}, {"chan", "通道"}, {"go", "并发"},
            {"defer", "延迟"}, {"range", "遍历"}, {"byte", "字节"}, {"rune", "字符码"}, {"error", "错误"},
            {"make", "新建"}, {"len", "长度"}, {"cap", "容量"}, {"append", "追加"}, {"copy", "复制"},
            {"delete", "删除"}, {"close", "关闭"}, {"panic", "恐慌"}, {"recover", "恢复"}, {"fmt", "格式化包"},
            {"Println", "输出一行"}, {"Printf", "格式化输出"}, {"Sprintf", "格式化字符串"},
            {"New", "新建"}, {"int64", "六十四位整数"}, {"float64", "双精度"},
        });

        String[][] ext = {
            {".c", "c"}, {".h", "c"}, {".cpp", "cpp"}, {".cc", "cpp"}, {".cxx", "cpp"},
            {".hpp", "cpp"}, {".hh", "cpp"}, {".cs", "csharp"}, {".rs", "rust"}, {".go", "go"},
        };
        for (String[] p : ext) EXT_MAP.put(p[0], p[1]);

        String[][] tag = {
            {"c", "ccn"}, {"cpp", "cppcn"}, {"rust", "rustcn"}, {"go", "gocn"}, {"csharp", "csharpcn"},
        };
        for (String[] p : tag) {
            LANG_CN_TAG.put(p[0], p[1]);
            TAG_TO_LANG.put(p[1], p[0]);
        }
    }

    private static void put(String lang, String[][] pairs) {
        Map<String, String> m = new HashMap<>();
        for (String[] p : pairs) m.put(p[0], p[1]);
        LANG_MAPS.put(lang, m);
    }

    private static Map<String, String> buildMap(String lang) {
        Map<String, String> m = new HashMap<>(COMMON);
        Map<String, String> extra = LANG_MAPS.get(lang);
        if (extra != null) m.putAll(extra);
        return m;
    }

    private static Map<String, String> reverse(Map<String, String> m) {
        Map<String, String> r = new HashMap<>();
        for (Map.Entry<String, String> e : m.entrySet()) r.put(e.getValue(), e.getKey());
        return r;
    }

    private enum Kind { COMMENT, STRING, CHAR, NUMBER, IDENT, WS, OP }

    private static final class Token {
        final Kind kind;
        final String text;
        Token(Kind k, String t) { kind = k; text = t; }
    }

    private static boolean isIdentStart(char c) {
        return c == '_' || (c >= 'a' && c <= 'z') || (c >= 'A' && c <= 'Z');
    }
    private static boolean isIdentChar(char c) {
        return isIdentStart(c) || (c >= '0' && c <= '9');
    }
    private static boolean isCJK(char c) { return c >= 0x4E00 && c <= 0x9FFF; }

    private static List<Token> tokenize(String src, String lang) {
        List<Token> toks = new ArrayList<>();
        int i = 0, n = src.length();
        while (i < n) {
            char ch = src.charAt(i);
            // 行注释
            if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '/') {
                int j = i;
                while (j < n && src.charAt(j) != '\n') j++;
                toks.add(new Token(Kind.COMMENT, src.substring(i, j)));
                i = j; continue;
            }
            // 块注释
            if (ch == '/' && i + 1 < n && src.charAt(i + 1) == '*') {
                int k = i + 2;
                while (k < n && !(src.charAt(k) == '*' && k + 1 < n && src.charAt(k + 1) == '/')) k++;
                k = Math.min(n, k + 2);
                toks.add(new Token(Kind.COMMENT, src.substring(i, k)));
                i = k; continue;
            }
            // 普通字符串
            if (ch == '"') {
                int s = i + 1;
                while (s < n) {
                    if (src.charAt(s) == '\\') { s += 2; continue; }
                    if (src.charAt(s) == '"') { s++; break; }
                    s++;
                }
                toks.add(new Token(Kind.STRING, src.substring(i, s)));
                i = s; continue;
            }
            // C# 逐字字符串
            if ("csharp".equals(lang) && ch == '@' && i + 1 < n && src.charAt(i + 1) == '"') {
                int q = i + 2;
                while (q < n) {
                    if (src.charAt(q) == '"' && q + 1 < n && src.charAt(q + 1) == '"') { q += 2; continue; }
                    if (src.charAt(q) == '"') { q++; break; }
                    q++;
                }
                toks.add(new Token(Kind.STRING, src.substring(i, q)));
                i = q; continue;
            }
            // Rust 原始字符串
            if ("rust".equals(lang) && ch == 'r') {
                int hash = i + 1;
                StringBuilder hashes = new StringBuilder();
                while (hash < n && src.charAt(hash) == '#') { hashes.append('#'); hash++; }
                if (hash < n && src.charAt(hash) == '"') {
                    int rq = hash + 1;
                    String end = "\"" + hashes;
                    while (rq < n) {
                        if (src.startsWith(end, rq)) { rq += end.length(); break; }
                        rq++;
                    }
                    toks.add(new Token(Kind.STRING, src.substring(i, rq)));
                    i = rq; continue;
                }
            }
            // Go 原始字符串
            if ("go".equals(lang) && ch == '`') {
                int bt = i + 1;
                while (bt < n && src.charAt(bt) != '`') bt++;
                bt = Math.min(n, bt + 1);
                toks.add(new Token(Kind.STRING, src.substring(i, bt)));
                i = bt; continue;
            }
            // 字符字面量
            if (ch == '\'') {
                int c = i + 1;
                while (c < n) {
                    if (src.charAt(c) == '\\') { c += 2; continue; }
                    if (src.charAt(c) == '\'') { c++; break; }
                    c++;
                }
                toks.add(new Token(Kind.CHAR, src.substring(i, c)));
                i = c; continue;
            }
            // 数字
            if (ch >= '0' && ch <= '9') {
                int num = i;
                while (num < n && isIdentChar(src.charAt(num))) num++;
                toks.add(new Token(Kind.NUMBER, src.substring(i, num)));
                i = num; continue;
            }
            // 标识符 / 中文词
            if (isIdentStart(ch) || isCJK(ch)) {
                int id = i;
                while (id < n && (isIdentChar(src.charAt(id)) || isCJK(src.charAt(id)))) id++;
                toks.add(new Token(Kind.IDENT, src.substring(i, id)));
                i = id; continue;
            }
            // 空白
            if (ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r') {
                int w = i;
                while (w < n && (src.charAt(w) == ' ' || src.charAt(w) == '\t'
                        || src.charAt(w) == '\n' || src.charAt(w) == '\r')) w++;
                toks.add(new Token(Kind.WS, src.substring(i, w)));
                i = w; continue;
            }
            toks.add(new Token(Kind.OP, String.valueOf(ch)));
            i++;
        }
        return toks;
    }

    private static boolean isASCIIIdent(String s) {
        if (s.isEmpty() || !isIdentStart(s.charAt(0))) return false;
        for (int k = 1; k < s.length(); k++) if (!isIdentChar(s.charAt(k))) return false;
        return true;
    }

    private static boolean isCNIdent(String s) {
        if (s.isEmpty() || !isCJK(s.charAt(0))) return false;
        for (int k = 1; k < s.length(); k++) {
            char c = s.charAt(k);
            if (!isCJK(c) && !(c >= '0' && c <= '9') && c != '_') return false;
        }
        return true;
    }

    /** dir: "en2zh" | "zh2en" */
    public static String translate(String src, String lang, String dir) {
        Map<String, String> fwd = "en2zh".equals(dir) ? buildMap(lang) : reverse(buildMap(lang));
        List<Token> toks = tokenize(src, lang);
        StringBuilder out = new StringBuilder();
        for (Token tk : toks) {
            if (tk.kind == Kind.IDENT) {
                if ("en2zh".equals(dir) && isASCIIIdent(tk.text)) {
                    String v = fwd.get(tk.text);
                    if (v != null) { out.append(v); continue; }
                } else if ("zh2en".equals(dir) && isCNIdent(tk.text)) {
                    String v = fwd.get(tk.text);
                    if (v != null) { out.append(v); continue; }
                }
                out.append(tk.text);
            } else {
                out.append(tk.text);
            }
        }
        return out.toString();
    }

    public static String langFromName(String name) {
        int idx = name.lastIndexOf('.');
        if (idx < 0) return "cpp";
        String ext = name.substring(idx + 1).toLowerCase();
        if (TAG_TO_LANG.containsKey(ext)) return TAG_TO_LANG.get(ext);
        String v = EXT_MAP.get("." + ext);
        return v != null ? v : "cpp";
    }

    public static String exportZhName(String name, String lang) {
        int idx = name.lastIndexOf('.');
        String base = idx < 0 ? name : name.substring(0, idx);
        String tag = LANG_CN_TAG.get(lang);
        if (tag == null) tag = "cn";
        return base + "." + tag;
    }

    public static String exportEnName(String name) {
        int idx = name.lastIndexOf('.');
        if (idx < 0) return name + ".en";
        return name.substring(0, idx) + ".en" + name.substring(idx);
    }
}
