package main

// 汉化引擎（原生 Go 实现，无 HTML / 无 WebView）
// 支持 C / C++ / C# / Rust / Go
// en2zh: 英文源码 -> 中文套壳；zh2en: 中文套壳 -> 回译编排

var commonMap = map[string]string{
	"int": "整数", "char": "字符", "double": "双精度", "float": "单精度", "void": "无",
	"bool": "布尔", "boolean": "布尔", "true": "真", "false": "假",
	"if": "如果", "else": "否则", "for": "对于", "while": "当", "do": "执行",
	"switch": "分支", "case": "情况", "default": "默认", "break": "跳出", "continue": "继续",
	"return": "返回", "struct": "结构体", "class": "类", "enum": "枚举", "const": "常量",
	"static": "静态", "public": "公有", "private": "私有", "protected": "保护",
	"new": "新建", "delete": "删除", "null": "空", "nil": "空", "this": "本对象",
	"sizeof": "字节大小", "typedef": "类型别名", "template": "模板", "namespace": "命名空间",
	"using": "引入", "virtual": "虚", "override": "重写", "readonly": "只读", "var": "变量",
	"string": "字符串", "object": "对象", "interface": "接口", "type": "类型", "map": "映射",
	"main": "主函数",
}

var langMaps = map[string]map[string]string{
	"c": {
		"include": "包含", "define": "定义", "defined": "已定义", "undef": "取消定义",
		"ifdef": "如果已定义", "ifndef": "如果未定义", "endif": "结束条件", "extern": "外部",
		"register": "寄存器", "union": "联合体", "goto": "跳转", "unsigned": "无符号",
		"signed": "有符号", "long": "长", "short": "短", "volatile": "易变", "auto": "自动类型",
		"stdio": "标准输入输出", "printf": "格式化输出", "scanf": "格式化输入",
		"malloc": "申请内存", "free": "释放内存", "size_t": "长度整数",
	},
	"cpp": {
		"include": "包含", "define": "定义", "defined": "已定义", "undef": "取消定义",
		"auto": "自动类型", "typename": "类型名", "volatile": "易变", "unsigned": "无符号",
		"signed": "有符号", "long": "长", "short": "短", "extern": "外部", "union": "联合体",
		"goto": "跳转", "friend": "友元", "inline": "内联", "explicit": "显式",
		"mutable": "可变", "operator": "运算符", "try": "尝试", "catch": "捕获", "throw": "抛出",
		"noexcept": "不抛异常", "nullptr": "空指针", "constexpr": "常量表达式", "std": "标准库",
		"cout": "标准输出", "cin": "标准输入", "endl": "换行", "vector": "动态数组",
		"pair": "键值对", "string": "字符串", "map": "映射", "unordered_map": "散列映射",
		"set": "集合", "stack": "栈", "queue": "队列", "shared_ptr": "共享指针",
		"unique_ptr": "独占指针",
	},
	"csharp": {
		"async": "异步", "await": "等待", "sealed": "密封", "abstract": "抽象", "event": "事件",
		"delegate": "委托", "foreach": "逐个", "in": "于", "out": "输出", "ref": "引用",
		"is": "是", "as": "转为", "base": "基类", "get": "取值", "set": "赋值", "value": "值",
		"dynamic": "动态", "Task": "任务", "List": "列表", "Dictionary": "字典",
		"Console": "控制台", "WriteLine": "输出一行", "Write": "输出", "ReadLine": "读取一行",
		"bool": "布尔", "void": "无",
	},
	"rust": {
		"fn": "函数", "let": "绑定", "mut": "可变", "pub": "公开", "impl": "实现",
		"trait": "特征", "match": "匹配", "loop": "循环", "mod": "模块", "type": "类型",
		"where": "约束", "ref": "借用", "Self": "本类型", "self": "本对象", "Some": "有值",
		"None": "无值", "Ok": "成功", "Err": "错误", "Option": "可选", "Result": "结果",
		"Vec": "动态数组", "String": "字符串", "str": "字符串切片", "Box": "装箱",
		"i32": "三十二位整数", "i64": "六十四位整数", "u32": "无符号三十二位整数",
		"u64": "无符号六十四位整数", "usize": "长度整数", "isize": "有符号长度整数",
		"println": "打印", "print": "不换行打印", "vec": "数组宏",
	},
	"go": {
		"package": "包", "import": "引入", "func": "函数", "var": "变量", "const": "常量",
		"type": "类型", "struct": "结构体", "interface": "接口", "chan": "通道", "go": "并发",
		"defer": "延迟", "range": "遍历", "byte": "字节", "rune": "字符码", "error": "错误",
		"make": "新建", "len": "长度", "cap": "容量", "append": "追加", "copy": "复制",
		"delete": "删除", "close": "关闭", "panic": "恐慌", "recover": "恢复", "fmt": "格式化包",
		"Println": "输出一行", "Printf": "格式化输出", "Sprintf": "格式化字符串",
		"New": "新建", "int64": "六十四位整数", "float64": "双精度",
	},
}

var extMap = map[string]string{
	".c": "c", ".h": "c", ".cpp": "cpp", ".cc": "cpp", ".cxx": "cpp", ".hpp": "cpp",
	".hh": "cpp", ".cs": "csharp", ".rs": "rust", ".go": "go",
}

// 中文汉化标记：语言码 + cn
var langCnTag = map[string]string{
	"c": "ccn", "cpp": "cppcn", "rust": "rustcn", "go": "gocn", "csharp": "csharpcn",
}

var tagToLang = map[string]string{}

func init() {
	for k, v := range langCnTag {
		tagToLang[v] = k
	}
}

func buildMap(lang string) map[string]string {
	m := make(map[string]string, len(commonMap))
	for k, v := range commonMap {
		m[k] = v
	}
	for k, v := range langMaps[lang] {
		m[k] = v
	}
	return m
}

func reverseMap(m map[string]string) map[string]string {
	r := make(map[string]string, len(m))
	for k, v := range m {
		r[v] = k
	}
	return r
}

func isASCIIIdentStart(ch byte) bool {
	return ch == '_' || (ch >= 'a' && ch <= 'z') || (ch >= 'A' && ch <= 'Z')
}
func isASCIIIdentChar(ch byte) bool {
	return isASCIIIdentStart(ch) || (ch >= '0' && ch <= '9')
}
func isDigit(ch byte) bool { return ch >= '0' && ch <= '9' }
func isCJK(r rune) bool    { return r >= 0x4E00 && r <= 0x9FFF }

type tokKind string

const (
	tokComment tokKind = "comment"
	tokString  tokKind = "string"
	tokChar    tokKind = "char"
	tokNumber  tokKind = "number"
	tokIdent   tokKind = "ident"
	tokWS      tokKind = "ws"
	tokOp      tokKind = "op"
)

type token struct {
	Kind tokKind
	Text string
}

func tokenize(src string, lang string) []token {
	runes := []rune(src)
	n := len(runes)
	var toks []token
	i := 0

	push := func(k tokKind, t string) { toks = append(toks, token{Kind: k, Text: t}) }

	for i < n {
		ch := runes[i]

		// 行注释
		if ch == '/' && i+1 < n && runes[i+1] == '/' {
			j := i
			for j < n && runes[j] != '\n' {
				j++
			}
			push(tokComment, string(runes[i:j]))
			i = j
			continue
		}
		// 块注释
		if ch == '/' && i+1 < n && runes[i+1] == '*' {
			k := i + 2
			for k < n && !(runes[k] == '*' && k+1 < n && runes[k+1] == '/') {
				k++
			}
			if k+2 <= n {
				k += 2
			}
			push(tokComment, string(runes[i:k]))
			i = k
			continue
		}
		// 普通字符串
		if ch == '"' {
			s := i + 1
			for s < n {
				if runes[s] == '\\' {
					s += 2
					continue
				}
				if runes[s] == '"' {
					s++
					break
				}
				s++
			}
			push(tokString, string(runes[i:s]))
			i = s
			continue
		}
		// C# 逐字字符串 @"..."
		if lang == "csharp" && ch == '@' && i+1 < n && runes[i+1] == '"' {
			q := i + 2
			for q < n {
				if runes[q] == '"' && q+1 < n && runes[q+1] == '"' {
					q += 2
					continue
				}
				if runes[q] == '"' {
					q++
					break
				}
				q++
			}
			push(tokString, string(runes[i:q]))
			i = q
			continue
		}
		// Rust 原始字符串 r"..." / r#"..."#
		if lang == "rust" && ch == 'r' {
			hash := i + 1
			hashes := ""
			for hash < n && runes[hash] == '#' {
				hashes += "#"
				hash++
			}
			if hash < n && runes[hash] == '"' {
				rq := hash + 1
				end := "\"" + hashes
				for rq < n {
					if string(runes[rq:]) != "" && startsWith(string(runes[rq:]), end) {
						rq += len([]rune(end))
						break
					}
					rq++
				}
				push(tokString, string(runes[i:rq]))
				i = rq
				continue
			}
		}
		// Go 原始字符串 `...`
		if lang == "go" && ch == '`' {
			bt := i + 1
			for bt < n && runes[bt] != '`' {
				bt++
			}
			if bt+1 <= n {
				bt++
			}
			push(tokString, string(runes[i:bt]))
			i = bt
			continue
		}
		// 字符字面量
		if ch == '\'' {
			c := i + 1
			for c < n {
				if runes[c] == '\\' {
					c += 2
					continue
				}
				if runes[c] == '\'' {
					c++
					break
				}
				c++
			}
			push(tokChar, string(runes[i:c]))
			i = c
			continue
		}
		// 数字
		if isDigit(byte(ch)) {
			num := i
			for num < n && isASCIIIdentChar(byte(runes[num])) {
				num++
			}
			push(tokNumber, string(runes[i:num]))
			i = num
			continue
		}
		// 标识符 / 中文词
		if isASCIIIdentStart(byte(ch)) || isCJK(ch) {
			id := i
			for id < n && (isASCIIIdentChar(byte(runes[id])) || isCJK(runes[id])) {
				id++
			}
			push(tokIdent, string(runes[i:id]))
			i = id
			continue
		}
		// 空白
		if ch == ' ' || ch == '\t' || ch == '\n' || ch == '\r' {
			w := i
			for w < n && (runes[w] == ' ' || runes[w] == '\t' || runes[w] == '\n' || runes[w] == '\r') {
				w++
			}
			push(tokWS, string(runes[i:w]))
			i = w
			continue
		}
		push(tokOp, string(runes[i]))
		i++
	}
	return toks
}

func startsWith(s, prefix string) bool {
	return len(s) >= len(prefix) && s[:len(prefix)] == prefix
}

func isASCIIIdent(s string) bool {
	if s == "" || !isASCIIIdentStart(byte(s[0])) {
		return false
	}
	for i := 1; i < len(s); i++ {
		if !isASCIIIdentChar(byte(s[i])) {
			return false
		}
	}
	return true
}

func isCNIdent(s string) bool {
	r := []rune(s)
	if len(r) == 0 || !isCJK(r[0]) {
		return false
	}
	for _, c := range r[1:] {
		if !isCJK(c) && !(c >= '0' && c <= '9') && c != '_' {
			return false
		}
	}
	return true
}

// Translate 按方向翻译；dir 为 "en2zh" 或 "zh2en"
func Translate(src, lang, dir string) string {
	var fwd map[string]string
	if dir == "en2zh" {
		fwd = buildMap(lang)
	} else {
		fwd = reverseMap(buildMap(lang))
	}
	toks := tokenize(src, lang)
	out := ""
	for _, tk := range toks {
		if tk.Kind == tokIdent {
			if dir == "en2zh" && isASCIIIdent(tk.Text) {
				if v, ok := fwd[tk.Text]; ok {
					out += v
					continue
				}
			} else if dir == "zh2en" && isCNIdent(tk.Text) {
				if v, ok := fwd[tk.Text]; ok {
					out += v
					continue
				}
			}
			out += tk.Text
		} else {
			out += tk.Text
		}
	}
	return out
}

// LangFromName 从文件名反查语言
func LangFromName(name string) string {
	idx := lastIndex(name, '.')
	if idx < 0 {
		return "cpp"
	}
	ext := toLower(name[idx+1:])
	if l, ok := tagToLang[ext]; ok {
		return l
	}
	if l, ok := extMap["."+ext]; ok {
		return l
	}
	return "cpp"
}

// ExportZhName 导出中文套壳文件名：main.cpp -> main.cppcn
func ExportZhName(name, lang string) string {
	idx := lastIndex(name, '.')
	base := name
	if idx >= 0 {
		base = name[:idx]
	}
	tag := langCnTag[lang]
	if tag == "" {
		tag = "cn"
	}
	return base + "." + tag
}

// ExportEnName 导出回译文件名：main.cpp -> main.en.cpp
func ExportEnName(name string) string {
	idx := lastIndex(name, '.')
	if idx < 0 {
		return name + ".en"
	}
	return name[:idx] + ".en" + name[idx:]
}

func lastIndex(s string, c byte) int {
	for i := len(s) - 1; i >= 0; i-- {
		if s[i] == c {
			return i
		}
	}
	return -1
}

func toLower(s string) string {
	b := []byte(s)
	for i := range b {
		if b[i] >= 'A' && b[i] <= 'Z' {
			b[i] += 32
		}
	}
	return string(b)
}
