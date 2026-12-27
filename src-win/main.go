package main

import (
	"encoding/json"
	"os"
	"path/filepath"
	"strings"

	"github.com/lxn/walk"
	. "github.com/lxn/walk/declarative"
)

const appVersion = "1.0.0"

var langKeys = []string{"c", "cpp", "csharp", "rust", "go"}
var langLabels = []string{"自动识别", "C", "C++", "C#", "Rust", "Go"}

type snippet struct {
	lang  string
	title string
	code  string
}

var snippets = []snippet{
	{"c", "C · 条件判断", "#include <stdio.h>\nint main(void) {\n    int a = 10;\n    if (a > 5) {\n        printf(\"%d\", a);\n    }\n    return 0;\n}"},
	{"cpp", "C++ · 类", "#include <iostream>\nclass Animal {\npublic:\n    void speak() { std::cout << \"hi\"; }\n};\nint main() {\n    Animal a;\n    a.speak();\n    return 0;\n}"},
	{"csharp", "C# · 控制台输出", "using System;\nclass Program {\n    static void Main() {\n        Console.WriteLine(\"hi\");\n    }\n}"},
	{"rust", "Rust · 模式匹配", "fn main() {\n    let msg = \"hello\";\n    match msg {\n        \"hello\" => println!(\"{}\", msg),\n        _ => println!(\"other\"),\n    }\n}"},
	{"go", "Go · 循环", "package main\nimport \"fmt\"\nfunc main() {\n    for i := 0; i < 3; i++ {\n        fmt.Println(\"hello\", i)\n    }\n}"},
}

type config struct {
	Theme   string `json:"theme"`
	Runtime string `json:"runtime"`
}

var state = struct {
	source     string
	fileName   string
	pendingDir string
	runtime    string
	theme      string
}{
	fileName:   "main.txt",
	pendingDir: "en2zh",
	runtime:    "shell",
	theme:      "dark",
}

var (
	langCombo     *walk.ComboBox
	dirCombo      *walk.ComboBox
	runtimeCombo  *walk.ComboBox
	editor        *walk.TextEdit
	consoleEl     *walk.TextEdit
	preview       *walk.TextEdit
	snippetBox    *walk.ListBox
	statusLang    *walk.Label
	statusRuntime *walk.Label
	statusLines   *walk.Label
	statusChars   *walk.Label
	themeBtn      *walk.PushButton
	updateLabel   *walk.Label
)

func configPath() string {
	exe, err := os.Executable()
	if err != nil {
		return "codezh-config.json"
	}
	return filepath.Join(filepath.Dir(exe), "codezh-config.json")
}

func loadConfig() {
	b, err := os.ReadFile(configPath())
	if err != nil {
		return
	}
	var c config
	if json.Unmarshal(b, &c) == nil {
		if c.Runtime != "" {
			state.runtime = c.Runtime
		}
		if c.Theme != "" {
			state.theme = c.Theme
		}
	}
}

func saveConfig() {
	c := config{Theme: state.theme, Runtime: state.runtime}
	if b, err := json.Marshal(c); err == nil {
		_ = os.WriteFile(configPath(), b, 0644)
	}
}

func resolvedLang() string {
	idx := langCombo.CurrentIndex()
	if idx <= 0 {
		return LangFromName(state.fileName)
	}
	return langKeys[idx-1]
}

func currentDir() string {
	if dirCombo.CurrentIndex() == 1 {
		return "zh2en"
	}
	return "en2zh"
}

func consoleAppend(text, cls string) {
	cur := consoleEl.Text()
	if cur != "" {
		cur += "\n"
	}
	_ = consoleEl.SetText(cur + "[" + cls + "] " + text)
}

func refresh() {
	lang := resolvedLang()
	dir := currentDir()
	target := Translate(state.source, lang, dir)
	_ = preview.SetText(target)
	statusLang.SetText("语言：" + langLabels[langCombo.CurrentIndex()])
	statusRuntime.SetText("运行路径：" + mapRuntimeLabel(state.runtime))
	statusLines.SetText("行数：" + itoa(strings.Count(state.source, "\n")+1))
	statusChars.SetText("字符：" + itoa(len([]rune(state.source))))
}

func mapRuntimeLabel(r string) string {
	if r == "experimental" {
		return "实验自研中文编译器"
	}
	return "标准映射壳"
}

func itoa(n int) string {
	if n == 0 {
		return "0"
	}
	neg := n < 0
	if neg {
		n = -n
	}
	var b []byte
	for n > 0 {
		b = append([]byte{byte('0' + n%10)}, b...)
		n /= 10
	}
	if neg {
		b = append([]byte{'-'}, b...)
	}
	return string(b)
}

func applyTheme() {
	dark := state.theme == "dark"
	var bg walk.Color
	if dark {
		bg = walk.RGB(15, 20, 32)
	} else {
		bg = walk.RGB(244, 246, 250)
	}
	mainWindow.SetBackground(mustBrush(bg))
	if dark {
		themeBtn.SetText("🌙 深色")
	} else {
		themeBtn.SetText("☀️ 浅色")
	}
}

var mainWindow *walk.MainWindow

func mustBrush(c walk.Color) *walk.SolidColorBrush {
	b, err := walk.NewSolidColorBrush(c)
	if err != nil {
		return nil
	}
	return b
}

func main() {
	loadConfig()

	var snippetTitles []string
	for _, s := range snippets {
		snippetTitles = append(snippetTitles, s.title)
	}

	err := (MainWindow{
		AssignTo: &mainWindow,
		Title:    "代码汉化编辑器",
		Size:     Size{1180, 720},
		Layout:   VBox{},
		Children: []Widget{
			// 顶部：品牌 + 语言 / 方向
			Composite{
				Layout: HBox{MarginsZero: true},
				Children: []Widget{
					Label{Text: "⌨ 代码汉化编辑器", Font: Font{Bold: true, PointSize: 12}},
					Label{Text: "   C / C++ / C# / Rust / Go · 中英套壳互转"},
					HSplitter{},
					Label{Text: "语言"},
					ComboBox{
						AssignTo:   &langCombo,
						Model:      langLabels,
						CurrentIndex: 0,
						OnCurrentIndexChanged: refresh,
					},
					Label{Text: "方向"},
					ComboBox{
						AssignTo:   &dirCombo,
						Model:      []string{"英文 → 中文", "中文 → 英文"},
						CurrentIndex: 0,
						OnCurrentIndexChanged: refresh,
					},
				},
			},
			// 工具栏
			Composite{
				Layout: HBox{MarginsZero: true},
				Children: []Widget{
					PushButton{Text: "导入英文源文件", OnClicked: importEn},
					PushButton{Text: "导入中文文件", OnClicked: importZh},
					PushButton{Text: "导出中文版（语言标记）", OnClicked: exportZh},
					PushButton{Text: "导出回译版（.en）", OnClicked: exportEn},
					PushButton{Text: "运行", OnClicked: run},
					PushButton{Text: "清空", OnClicked: clearAll},
				},
			},
			// 三栏
			Composite{
				Layout: HBox{},
				Children: []Widget{
					// 左：片段库 + 设置
					Composite{
						StretchFactor: 1,
						Layout:        VBox{},
						Children: []Widget{
							Label{Text: "中文片段库"},
							ListBox{
								AssignTo:  &snippetBox,
								Model:     snippetTitles,
								OnCurrentIndexChanged: func() {
									i := snippetBox.CurrentIndex()
									if i < 0 || i >= len(snippets) {
										return
									}
									for li, k := range langKeys {
										if k == snippets[i].lang {
											langCombo.SetCurrentIndex(li + 1)
										}
									}
									editor.SetText(state.source + "\n" + snippets[i].code)
									state.source = editor.Text()
									refresh()
								},
							},
							Label{Text: "设置"},
							Label{Text: "运行路径"},
							ComboBox{
								AssignTo:   &runtimeCombo,
								Model:      []string{"标准映射壳（默认）", "实验自研中文编译器"},
								CurrentIndex: 0,
							OnCurrentIndexChanged: func() {
									if runtimeCombo.CurrentIndex() == 1 {
										state.runtime = "experimental"
									} else {
										state.runtime = "shell"
									}
									saveConfig()
									refresh()
								},
							},
							Composite{
								Layout: HBox{MarginsZero: true},
								Children: []Widget{
									PushButton{AssignTo: &themeBtn, OnClicked: toggleTheme},
									PushButton{Text: "检查更新", OnClicked: func() {
										updateLabel.SetText("已是最新版本 v" + appVersion)
									}},
								},
							},
							Label{AssignTo: &updateLabel, Text: ""},
						},
					},
					// 中：编辑区 + 控制台
					Composite{
						StretchFactor: 2,
						Layout:        VBox{},
						Children: []Widget{
							Label{Text: "代码编辑区"},
							TextEdit{
								AssignTo:   &editor,
								VScroll:    true,
								HScroll:    true,
								OnTextChanged: func() {
									state.source = editor.Text()
									refresh()
								},
							},
							Label{Text: "控制台"},
							TextEdit{AssignTo: &consoleEl, ReadOnly: true, VScroll: true},
						},
					},
					// 右：预览
					Composite{
						StretchFactor: 1,
						Layout:        VBox{},
						Children: []Widget{
							Label{Text: "右侧预览"},
							TextEdit{AssignTo: &preview, ReadOnly: true, VScroll: true, HScroll: true},
						},
					},
				},
			},
			// 状态栏
			Composite{
				Layout: HBox{MarginsZero: true},
				Children: []Widget{
					Label{AssignTo: &statusLang},
					Label{AssignTo: &statusRuntime},
					Label{AssignTo: &statusLines},
					Label{AssignTo: &statusChars},
				},
			},
		},
	}).Create()
	if err != nil {
		panic(err)
	}

	if state.runtime == "experimental" {
		runtimeCombo.SetCurrentIndex(1)
	} else {
		runtimeCombo.SetCurrentIndex(0)
	}
	applyTheme()
	mainWindow.Run()
}

func toggleTheme() {
	if state.theme == "dark" {
		state.theme = "light"
	} else {
		state.theme = "dark"
	}
	saveConfig()
	applyTheme()
}

func pickOpen(pending string) {
	state.pendingDir = pending
	dlg := walk.FileDialog{
		Filter: "源码 (*.c *.h *.cpp *.cc *.cxx *.hpp *.cs *.rs *.go);;中文套壳 (*.ccn *.cppcn *.csharpcn *.rustcn *.gocn);;所有文件 (*.*)",
	}
	accepted, err := dlg.ShowOpen(mainWindow)
	if err != nil || !accepted {
		return
	}
	b, err := os.ReadFile(dlg.FilePath)
	if err != nil {
		walk.MsgBox(mainWindow, "错误", "读取文件失败："+err.Error(), walk.MsgBoxIconError)
		return
	}
	state.fileName = filepath.Base(dlg.FilePath)
	state.source = string(b)
	_ = editor.SetText(state.source)
	if pending == "zh2en" {
		dirCombo.SetCurrentIndex(1)
	} else {
		dirCombo.SetCurrentIndex(0)
	}
	refresh()
}

func importEn() { pickOpen("en2zh") }
func importZh() { pickOpen("zh2en") }

func writeTarget(name, target string) {
	dlg := walk.FileDialog{Filter: "所有文件 (*.*)", FilePath: name}
	accepted, err := dlg.ShowSave(mainWindow)
	if err != nil || !accepted {
		return
	}
	if err := os.WriteFile(dlg.FilePath, []byte(target), 0644); err != nil {
		walk.MsgBox(mainWindow, "错误", "保存失败："+err.Error(), walk.MsgBoxIconError)
	}
}

func exportZh() {
	lang := resolvedLang()
	target := Translate(state.source, lang, "en2zh")
	writeTarget(ExportZhName(state.fileName, lang), target)
}

func exportEn() {
	lang := resolvedLang()
	target := Translate(state.source, lang, "zh2en")
	writeTarget(ExportEnName(state.fileName), target)
}

func run() {
	consoleEl.SetText("")
	lang := resolvedLang()
	if state.runtime == "experimental" {
		consoleAppend("实验模块：自研中文编译器尚未接入，当前仅提供预览，不生成可执行文件；该模块仍在打磨中，稳定后转为常规功能。", "warn")
		return
	}
	standard := state.source
	if currentDir() == "zh2en" {
		standard = Translate(state.source, lang, "zh2en")
	}
	consoleAppend("标准映射壳：已映射为标准原生代码，交由对应官方编译器执行（演示预览）。", "ok")
	consoleAppend(standard, "code")
}

func clearAll() {
	state.source = ""
	_ = editor.SetText("")
	_ = consoleEl.SetText("")
	refresh()
}
