package main

import "testing"

func TestTranslateRoundTripC(t *testing.T) {
	src := "#include <stdio.h>\nint main(void) {\n    int a = 10;\n    if (a > 5) printf(\"%d\", a);\n    return 0;\n}"
	zh := Translate(src, "c", "en2zh")
	back := Translate(zh, "c", "zh2en")
	if back != src {
		t.Errorf("回译不一致:\n got: %q\nwant: %q", back, src)
	}
}

func TestExportNames(t *testing.T) {
	if got := ExportZhName("main.cpp", "cpp"); got != "main.cppcn" {
		t.Errorf("ExportZhName = %s", got)
	}
	if got := ExportEnName("main.cpp"); got != "main.en.cpp" {
		t.Errorf("ExportEnName = %s", got)
	}
}

func TestLangFromName(t *testing.T) {
	if LangFromName("main.cppcn") != "cpp" {
		t.Error("cppcn 反查失败")
	}
	if LangFromName("x.rs") != "rust" {
		t.Error("rs 反查失败")
	}
}
