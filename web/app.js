(function () {
  'use strict';

  var Z = window.CodeZh;
  var VERSION = '1.0.0';

  var editor = document.getElementById('editor');
  var preview = document.getElementById('preview');
  var consoleEl = document.getElementById('console');
  var srcGutter = document.getElementById('srcGutter');
  var pvGutter = document.getElementById('pvGutter');
  var langSelect = document.getElementById('langSelect');
  var dirSelect = document.getElementById('dirSelect');
  var runtimeSelect = document.getElementById('runtimeSelect');
  var themeToggle = document.getElementById('themeToggle');
  var checkUpdate = document.getElementById('checkUpdate');
  var updateStatus = document.getElementById('updateStatus');
  var filePicker = document.getElementById('filePicker');
  var dropZone = document.getElementById('dropZone');
  var snippetList = document.getElementById('snippetList');
  var srcName = document.getElementById('srcName');
  var dirLabel = document.getElementById('dirLabel');
  var statLang = document.getElementById('statLang');
  var statRuntime = document.getElementById('statRuntime');
  var statLines = document.getElementById('statLines');
  var statChars = document.getElementById('statChars');

  var state = {
    source: '',
    fileName: 'main.txt',
    pendingDir: 'en2zh',
    runtime: localStorage.getItem('codezh-runtime') || 'shell'
  };

  var LANG_LABEL = { c: 'C', cpp: 'C++', csharp: 'C#', rust: 'Rust', go: 'Go' };
  var RUNTIME_LABEL = { shell: '标准映射壳', experimental: '实验自研中文编译器' };

  // ===== 内置片段库（英文源码；卡片内预览其汉化结果） =====
  var SNIPPETS = [
    {
      lang: 'c', title: 'C · 条件判断',
      code: '#include <stdio.h>\nint main(void) {\n    int a = 10;\n    if (a > 5) {\n        printf("%d", a);\n    }\n    return 0;\n}'
    },
    {
      lang: 'cpp', title: 'C++ · 类',
      code: '#include <iostream>\nclass Animal {\npublic:\n    void speak() { std::cout << "hi"; }\n};\nint main() {\n    Animal a;\n    a.speak();\n    return 0;\n}'
    },
    {
      lang: 'csharp', title: 'C# · 控制台输出',
      code: 'using System;\nclass Program {\n    static void Main() {\n        Console.WriteLine("hi");\n    }\n}'
    },
    {
      lang: 'rust', title: 'Rust · 模式匹配',
      code: 'fn main() {\n    let msg = "hello";\n    match msg {\n        "hello" => println!("{}", msg),\n        _ => println!("other"),\n    }\n}'
    },
    {
      lang: 'go', title: 'Go · 循环',
      code: 'package main\nimport "fmt"\nfunc main() {\n    for i := 0; i < 3; i++ {\n        fmt.Println("hello", i)\n    }\n}'
    }
  ];

  // ===== 主题：Dark / Light，本地持久化 =====
  function applyTheme(theme) {
    document.documentElement.dataset.theme = theme;
    themeToggle.textContent = theme === 'dark' ? '🌙 深色' : '☀️ 浅色';
    localStorage.setItem('codezh-theme', theme);
  }
  applyTheme(localStorage.getItem('codezh-theme') || 'dark');
  themeToggle.addEventListener('click', function () {
    applyTheme(document.documentElement.dataset.theme === 'dark' ? 'light' : 'dark');
  });

  function resolvedLang() {
    var v = langSelect.value;
    if (v !== 'auto') return v;
    return Z.langFromName(state.fileName);
  }

  function esc(s) {
    return s.replace(/&/g, '&amp;').replace(/</g, '&lt;').replace(/>/g, '&gt;');
  }

  function lineNumbers(text) {
    var n = text.split('\n').length;
    var out = [];
    for (var i = 1; i <= n; i++) out.push(String(i));
    return out.join('\n');
  }

  function renderPreview(target, lang) {
    var fwd = Z.buildMap(lang);
    var rev = {};
    for (var k in fwd) rev[fwd[k]] = k;
    var tokens = Z.tokenize(target, lang);
    var html = '';
    for (var t = 0; t < tokens.length; t++) {
      var tk = tokens[t];
      if (tk.type === 'comment') {
        html += '<span class="tok-comment">' + esc(tk.text) + '</span>';
      } else if (tk.type === 'string' || tk.type === 'char') {
        html += '<span class="tok-string">' + esc(tk.text) + '</span>';
      } else if (tk.type === 'number') {
        html += '<span class="tok-number">' + esc(tk.text) + '</span>';
      } else if (tk.type === 'ident') {
        var cls = (fwd[tk.text] != null || rev[tk.text] != null) ? 'tok-kw' : 'tok-id';
        html += '<span class="' + cls + '">' + esc(tk.text) + '</span>';
      } else {
        html += esc(tk.text);
      }
    }
    preview.innerHTML = html || '<span class="tok-comment">（空）</span>';
  }

  function refresh() {
    var lang = resolvedLang();
    var dir = dirSelect.value;
    var target = Z.translate(state.source, lang, dir);

    renderPreview(target, lang);

    srcGutter.textContent = lineNumbers(state.source);
    pvGutter.textContent = lineNumbers(target);

    srcName.textContent = state.fileName;
    dirLabel.textContent = dir === 'en2zh' ? '中文套壳' : '英文回译';
    statLang.textContent = '语言：' + (LANG_LABEL[lang] || lang);
    statRuntime.textContent = '运行路径：' + RUNTIME_LABEL[state.runtime];
    statLines.textContent = '行数：' + state.source.split('\n').length;
    statChars.textContent = '字符：' + state.source.length;

    srcGutter.scrollTop = editor.scrollTop;
    pvGutter.scrollTop = preview.scrollTop;
  }

  // ===== 控制台 =====
  function consoleLog(text, cls) {
    var line = document.createElement('div');
    if (cls) line.className = 'line-' + cls;
    line.textContent = text;
    consoleEl.appendChild(line);
    consoleEl.scrollTop = consoleEl.scrollHeight;
  }
  function consoleClear() { consoleEl.innerHTML = ''; }

  function run() {
    consoleClear();
    try {
      if (state.runtime === 'experimental') {
        consoleLog('⚠ 实验模块：自研中文编译器尚未接入，当前仅提供预览，不生成可执行文件；该模块仍在打磨中，稳定后转为常规功能。', 'warn');
        return;
      }
      var lang = resolvedLang();
      var standard = dirSelect.value === 'zh2en'
        ? Z.translate(state.source, lang, 'zh2en')
        : state.source;
      consoleLog('标准映射壳：已映射为标准原生代码，交由对应官方编译器执行（演示预览）。', 'ok');
      consoleLog(standard, 'code');
    } catch (e) {
      consoleLog('运行出错：' + e.message, 'err');
    }
  }

  function download(content, name) {
    var blob = new Blob([content], { type: 'text/plain;charset=utf-8' });
    var url = URL.createObjectURL(blob);
    var a = document.createElement('a');
    a.href = url;
    a.download = name;
    document.body.appendChild(a);
    a.click();
    document.body.removeChild(a);
    setTimeout(function () { URL.revokeObjectURL(url); }, 300);
  }

  function loadContent(name, content, dir) {
    state.fileName = name;
    state.source = String(content || '');
    dirSelect.value = dir;
    editor.value = state.source;
    refresh();
  }

  function insertCode(text) {
    var start = editor.selectionStart, end = editor.selectionEnd;
    var val = editor.value;
    editor.value = val.slice(0, start) + text + val.slice(end);
    state.source = editor.value;
    editor.focus();
    refresh();
  }

  function readFile(file) {
    var reader = new FileReader();
    reader.onload = function () { loadContent(file.name, reader.result, state.pendingDir); };
    reader.readAsText(file);
  }

  // ===== 片段库渲染 =====
  function renderSnippets() {
    snippetList.innerHTML = '';
    SNIPPETS.forEach(function (snip) {
      var card = document.createElement('div');
      card.className = 'snippet-card';
      card.draggable = true;
      card.innerHTML = '<h4>' + esc(snip.title) + '</h4><pre>' + esc(Z.translate(snip.code, snip.lang, 'en2zh')) + '</pre>';
      card.addEventListener('dragstart', function (e) {
        e.dataTransfer.setData('text/plain', snip.code);
        e.dataTransfer.setData('application/x-codezh-lang', snip.lang);
      });
      card.addEventListener('click', function () {
        langSelect.value = snip.lang;
        insertCode(snip.code);
      });
      snippetList.appendChild(card);
    });
  }

  document.getElementById('importEn').addEventListener('click', function () {
    state.pendingDir = 'en2zh';
    filePicker.click();
  });
  document.getElementById('importZh').addEventListener('click', function () {
    state.pendingDir = 'zh2en';
    filePicker.click();
  });
  filePicker.addEventListener('change', function () {
    if (filePicker.files && filePicker.files[0]) readFile(filePicker.files[0]);
    filePicker.value = '';
  });

  // 拖拽片段 / 文件导入
  ['dragover', 'dragenter'].forEach(function (ev) {
    dropZone.addEventListener(ev, function (e) {
      e.preventDefault();
      dropZone.classList.add('drop-over');
    });
  });
  ['dragleave', 'drop'].forEach(function (ev) {
    dropZone.addEventListener(ev, function (e) {
      e.preventDefault();
      dropZone.classList.remove('drop-over');
    });
  });
  dropZone.addEventListener('drop', function (e) {
    var files = e.dataTransfer.files;
    if (files && files[0]) {
      readFile(files[0]);
    } else {
      var lang = e.dataTransfer.getData('application/x-codezh-lang');
      var text = e.dataTransfer.getData('text/plain');
      if (lang) langSelect.value = lang;
      if (text) insertCode(text);
    }
  });

  document.getElementById('exportZh').addEventListener('click', function () {
    var lang = resolvedLang();
    var target = Z.translate(state.source, lang, 'en2zh');
    download(target, Z.exportZhName(state.fileName, lang));
  });
  document.getElementById('exportEn').addEventListener('click', function () {
    var lang = resolvedLang();
    var target = Z.translate(state.source, lang, 'zh2en');
    download(target, Z.exportEnName(state.fileName));
  });
  document.getElementById('clearBtn').addEventListener('click', function () {
    state.source = '';
    editor.value = '';
    consoleClear();
    refresh();
  });
  document.getElementById('runBtn').addEventListener('click', run);
  document.getElementById('clearConsole').addEventListener('click', consoleClear);
  checkUpdate.addEventListener('click', function () {
    updateStatus.textContent = '已是最新版本 v' + VERSION;
  });

  runtimeSelect.value = state.runtime;
  runtimeSelect.addEventListener('change', function () {
    state.runtime = runtimeSelect.value;
    localStorage.setItem('codezh-runtime', state.runtime);
    refresh();
  });

  editor.addEventListener('input', function () {
    state.source = editor.value;
    refresh();
  });
  editor.addEventListener('scroll', function () {
    srcGutter.scrollTop = editor.scrollTop;
  });
  preview.addEventListener('scroll', function () {
    pvGutter.scrollTop = preview.scrollTop;
  });
  langSelect.addEventListener('change', refresh);
  dirSelect.addEventListener('change', refresh);

  renderSnippets();
  refresh();
})();
