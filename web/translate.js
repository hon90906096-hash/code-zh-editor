/*
 * 代码汉化核心引擎（纯 JS，无依赖）
 * 支持 C / C++ / C# / Rust / Go
 * en2zh: 英文源码 -> 中文套壳
 * zh2en: 中文套壳 -> 回译编排
 */
(function (global) {
  'use strict';

  // 通用关键词 / 类型 / 常用库名映射（英文 -> 中文）
  var COMMON = {
    'int': '整数',
    'char': '字符',
    'double': '双精度',
    'float': '单精度',
    'void': '无',
    'bool': '布尔',
    'boolean': '布尔',
    'true': '真',
    'false': '假',
    'if': '如果',
    'else': '否则',
    'for': '对于',
    'while': '当',
    'do': '执行',
    'switch': '分支',
    'case': '情况',
    'default': '默认',
    'break': '跳出',
    'continue': '继续',
    'return': '返回',
    'struct': '结构体',
    'class': '类',
    'enum': '枚举',
    'const': '常量',
    'static': '静态',
    'public': '公有',
    'private': '私有',
    'protected': '保护',
    'new': '新建',
    'delete': '删除',
    'null': '空',
    'nil': '空',
    'this': '本对象',
    'sizeof': '字节大小',
    'typedef': '类型别名',
    'template': '模板',
    'namespace': '命名空间',
    'using': '引入',
    'virtual': '虚',
    'override': '重写',
    'readonly': '只读',
    'var': '变量',
    'string': '字符串',
    'object': '对象',
    'interface': '接口',
    'type': '类型',
    'map': '映射',
    'main': '主函数'
  };

  var LANG_MAPS = {
    c: {
      'include': '包含',
      'define': '定义',
      'defined': '已定义',
      'undef': '取消定义',
      'ifdef': '如果已定义',
      'ifndef': '如果未定义',
      'endif': '结束条件',
      'extern': '外部',
      'register': '寄存器',
      'union': '联合体',
      'goto': '跳转',
      'unsigned': '无符号',
      'signed': '有符号',
      'long': '长',
      'short': '短',
      'volatile': '易变',
      'auto': '自动类型',
      'stdio': '标准输入输出',
      'printf': '格式化输出',
      'scanf': '格式化输入',
      'malloc': '申请内存',
      'free': '释放内存',
      'size_t': '长度整数'
    },
    cpp: {
      'include': '包含',
      'define': '定义',
      'defined': '已定义',
      'undef': '取消定义',
      'auto': '自动类型',
      'typename': '类型名',
      'volatile': '易变',
      'unsigned': '无符号',
      'signed': '有符号',
      'long': '长',
      'short': '短',
      'extern': '外部',
      'union': '联合体',
      'goto': '跳转',
      'friend': '友元',
      'inline': '内联',
      'explicit': '显式',
      'mutable': '可变',
      'operator': '运算符',
      'try': '尝试',
      'catch': '捕获',
      'throw': '抛出',
      'noexcept': '不抛异常',
      'nullptr': '空指针',
      'constexpr': '常量表达式',
      'std': '标准库',
      'cout': '标准输出',
      'cin': '标准输入',
      'endl': '换行',
      'vector': '动态数组',
      'pair': '键值对',
      'string': '字符串',
      'map': '映射',
      'unordered_map': '散列映射',
      'set': '集合',
      'stack': '栈',
      'queue': '队列',
      'shared_ptr': '共享指针',
      'unique_ptr': '独占指针',
      'cout': '标准输出'
    },
    csharp: {
      'async': '异步',
      'await': '等待',
      'sealed': '密封',
      'abstract': '抽象',
      'event': '事件',
      'delegate': '委托',
      'foreach': '逐个',
      'in': '于',
      'out': '输出',
      'ref': '引用',
      'is': '是',
      'as': '转为',
      'base': '基类',
      'get': '取值',
      'set': '赋值',
      'value': '值',
      'dynamic': '动态',
      'Task': '任务',
      'List': '列表',
      'Dictionary': '字典',
      'Console': '控制台',
      'WriteLine': '输出一行',
      'Write': '输出',
      'ReadLine': '读取一行',
      'bool': '布尔',
      'void': '无'
    },
    rust: {
      'fn': '函数',
      'let': '绑定',
      'mut': '可变',
      'pub': '公开',
      'impl': '实现',
      'trait': '特征',
      'match': '匹配',
      'loop': '循环',
      'mod': '模块',
      'type': '类型',
      'where': '约束',
      'ref': '借用',
      'Self': '本类型',
      'self': '本对象',
      'Some': '有值',
      'None': '无值',
      'Ok': '成功',
      'Err': '错误',
      'Option': '可选',
      'Result': '结果',
      'Vec': '动态数组',
      'String': '字符串',
      'str': '字符串切片',
      'Box': '装箱',
      'i32': '三十二位整数',
      'i64': '六十四位整数',
      'u32': '无符号三十二位整数',
      'u64': '无符号六十四位整数',
      'usize': '长度整数',
      'isize': '有符号长度整数',
      'println': '打印',
      'print': '不换行打印',
      'vec': '数组宏',
      'Some': '有值'
    },
    go: {
      'package': '包',
      'import': '引入',
      'func': '函数',
      'var': '变量',
      'const': '常量',
      'type': '类型',
      'struct': '结构体',
      'interface': '接口',
      'chan': '通道',
      'go': '并发',
      'defer': '延迟',
      'range': '遍历',
      'byte': '字节',
      'rune': '字符码',
      'error': '错误',
      'make': '新建',
      'len': '长度',
      'cap': '容量',
      'append': '追加',
      'copy': '复制',
      'delete': '删除',
      'close': '关闭',
      'panic': '恐慌',
      'recover': '恢复',
      'fmt': '格式化包',
      'Println': '输出一行',
      'Printf': '格式化输出',
      'Sprintf': '格式化字符串',
      'New': '新建',
      'int64': '六十四位整数',
      'float64': '双精度'
    }
  };

  // 合并通用表与语言专属表
  function buildMap(lang) {
    var map = {};
    var k;
    for (k in COMMON) map[k] = COMMON[k];
    var extra = LANG_MAPS[lang] || {};
    for (k in extra) map[k] = extra[k];
    return map;
  }

  function reverseMap(map) {
    var r = {};
    for (var k in map) r[map[k]] = k;
    return r;
  }

  // 扩展名 -> 语言
  var EXT_MAP = {
    '.c': 'c', '.h': 'c',
    '.cpp': 'cpp', '.cc': 'cpp', '.cxx': 'cpp', '.hpp': 'cpp', '.hh': 'cpp',
    '.cs': 'csharp',
    '.rs': 'rust',
    '.go': 'go'
  };

  // 中文汉化标记：语言码 + cn
  var LANG_CN_TAG = {
    c: 'ccn',
    cpp: 'cppcn',
    rust: 'rustcn',
    go: 'gocn',
    csharp: 'csharpcn'
  };
  var TAG_TO_LANG = {};
  for (var t in LANG_CN_TAG) TAG_TO_LANG[LANG_CN_TAG[t]] = t;

  function langFromName(name) {
    var idx = name.lastIndexOf('.');
    if (idx < 0) return 'cpp';
    var ext = name.slice(idx + 1).toLowerCase();
    if (TAG_TO_LANG[ext]) return TAG_TO_LANG[ext];
    return EXT_MAP['.' + ext] || 'cpp';
  }

  var IDENT_RE = /^[A-Za-z_][A-Za-z0-9_]*$/;
  var CN_IDENT_RE = /^[一-鿿][一-鿿0-9_]*$/;

  // 词法切分：保留注释、字符串、字符原样
  function tokenize(src, lang) {
    var tokens = [];
    var i = 0, n = src.length;
    function push(type, text) { tokens.push({ type: type, text: text }); }

    while (i < n) {
      var ch = src[i];

      // 行注释
      if (ch === '/' && src[i + 1] === '/') {
        var j = i;
        while (j < n && src[j] !== '\n') j++;
        push('comment', src.slice(i, j));
        i = j;
        continue;
      }
      // 块注释
      if (ch === '/' && src[i + 1] === '*') {
        var k = i + 2;
        while (k < n && !(src[k] === '*' && src[k + 1] === '/')) k++;
        k = Math.min(n, k + 2);
        push('comment', src.slice(i, k));
        i = k;
        continue;
      }
      // 普通字符串
      if (ch === '"') {
        var s = i + 1;
        while (s < n) {
          if (src[s] === '\\') { s += 2; continue; }
          if (src[s] === '"') { s++; break; }
          s++;
        }
        push('string', src.slice(i, s));
        i = s;
        continue;
      }
      // C# 逐字字符串 @"..."
      if (lang === 'csharp' && ch === '@' && src[i + 1] === '"') {
        var q = i + 2;
        while (q < n) {
          if (src[q] === '"' && src[q + 1] === '"') { q += 2; continue; }
          if (src[q] === '"') { q++; break; }
          q++;
        }
        push('string', src.slice(i, q));
        i = q;
        continue;
      }
      // Rust 原始字符串 r"..." / r#"..."#
      if (lang === 'rust' && ch === 'r') {
        var hash = i + 1;
        var hashes = '';
        while (hash < n && src[hash] === '#') { hashes += '#'; hash++; }
        if (src[hash] === '"') {
          var rq = hash + 1;
          var end = '"' + hashes;
          while (rq < n) {
            if (src.startsWith(end, rq)) { rq += end.length; break; }
            rq++;
          }
          push('string', src.slice(i, rq));
          i = rq;
          continue;
        }
      }
      // Go 原始字符串 `...`
      if (lang === 'go' && ch === '`') {
        var bt = i + 1;
        while (bt < n && src[bt] !== '`') bt++;
        bt = Math.min(n, bt + 1);
        push('string', src.slice(i, bt));
        i = bt;
        continue;
      }
      // 字符字面量
      if (ch === "'") {
        var c = i + 1;
        while (c < n) {
          if (src[c] === '\\') { c += 2; continue; }
          if (src[c] === "'") { c++; break; }
          c++;
        }
        push('char', src.slice(i, c));
        i = c;
        continue;
      }
      // 数字
      if (/[0-9]/.test(ch)) {
        var num = i;
        while (num < n && /[A-Za-z0-9_.xX]/.test(src[num])) num++;
        push('number', src.slice(i, num));
        i = num;
        continue;
      }
      // 标识符 / 中文词
      if (/[A-Za-z_一-鿿]/.test(ch)) {
        var id = i;
        while (id < n && /[A-Za-z0-9_一-鿿]/.test(src[id])) id++;
        push('ident', src.slice(i, id));
        i = id;
        continue;
      }
      // 空白
      if (/\s/.test(ch)) {
        var w = i;
        while (w < n && /\s/.test(src[w])) w++;
        push('ws', src.slice(i, w));
        i = w;
        continue;
      }
      // 其余符号
      push('op', ch);
      i++;
    }
    return tokens;
  }

  // dir: 'en2zh' | 'zh2en'
  function translate(src, lang, dir) {
    var map = dir === 'en2zh' ? buildMap(lang) : reverseMap(buildMap(lang));
    var tokens = tokenize(src, lang);
    var out = '';
    for (var t = 0; t < tokens.length; t++) {
      var tk = tokens[t];
      if (tk.type === 'ident') {
        if (dir === 'en2zh' && IDENT_RE.test(tk.text) && map[tk.text] != null) {
          out += map[tk.text];
        } else if (dir === 'zh2en' && CN_IDENT_RE.test(tk.text) && map[tk.text] != null) {
          out += map[tk.text];
        } else {
          out += tk.text;
        }
      } else {
        out += tk.text;
      }
    }
    return out;
  }

  // 导出中文套壳文件名：main.cpp -> main.cppcn（按语言标记）
  function exportZhName(name, lang) {
    var idx = name.lastIndexOf('.');
    var base = idx < 0 ? name : name.slice(0, idx);
    return base + '.' + (LANG_CN_TAG[lang] || 'cn');
  }

  // 导出回译文件名：main.cpp -> main.en.cpp
  function exportEnName(name) {
    var idx = name.lastIndexOf('.');
    if (idx < 0) return name + '.en';
    return name.slice(0, idx) + '.en' + name.slice(idx);
  }

  global.CodeZh = {
    translate: translate,
    tokenize: tokenize,
    langFromName: langFromName,
    exportZhName: exportZhName,
    exportEnName: exportEnName,
    langCnTag: LANG_CN_TAG,
    buildMap: buildMap
  };
})(typeof window !== 'undefined' ? window : globalThis);
