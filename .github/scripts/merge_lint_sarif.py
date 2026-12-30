"""모듈별 lint SARIF를 code scanning에 올릴 파일 하나로 합친다. (#261)

GitHub은 도구와 category가 같은 run 여러 개를 한 번에 올리면 거부한다 (2025-07부터).
그래서 run마다 모듈 이름으로 category(automationDetails.id)를 따로 붙인다.
run을 하나로 합치지 않는 이유: 결과의 ruleIndex가 run마다 자기 규칙 목록을 가리킨다.

사용: python3 merge_lint_sarif.py <출력 파일>
"""
import glob
import json
import os
import sys


def main() -> None:
    out_path = sys.argv[1]
    paths = sorted(glob.glob("**/build/reports/lint-results-*.sarif", recursive=True))
    if not paths:
        raise SystemExit("lint SARIF가 없다. lint가 먼저 돌아야 한다")

    merged = None
    for path in paths:
        with open(path, encoding="utf-8") as f:
            sarif = json.load(f)
        # app/build/reports/... → app, core/location/build/reports/... → core/location
        module = path.split("/build/reports/")[0]
        for run in sarif["runs"]:
            run["automationDetails"] = {"id": f"android-lint/{module}/"}
        if merged is None:
            merged = sarif
        else:
            merged["runs"].extend(sarif["runs"])

    os.makedirs(os.path.dirname(out_path) or ".", exist_ok=True)
    with open(out_path, "w", encoding="utf-8") as f:
        json.dump(merged, f)
    results = sum(len(run.get("results", [])) for run in merged["runs"])
    print(f"{len(paths)}개 모듈, 결과 {results}개 → {out_path}")


if __name__ == "__main__":
    main()
