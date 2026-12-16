---
name: session-wrap
description: 이 레포에서 작업을 마칠 때 쓴다. 작업 로그, 상태, 실험 기록을 한 번에 갱신한다.
---

1. 이번 세션의 변경과 측정 결과를 `git status`, `git diff`, 실험 파일에서 확인한다.
2. `docs/worklog/YYYY-MM.md`에 오늘 날짜(`## YYYY-MM-DD`)로 덧붙인다: 한 일, 확인한 것(측정값), 막힌 것, 다음. 파일이나 날짜가 없으면 만든다.
3. 실험 파일의 "왜 그런가"가 비어 있으면 사람에게 자기 말로 설명해 달라고 한다. 틀린 곳은 짚어 주고 대신 써 주지 않는다.
4. 방식을 골랐으면 `docs/decisions/_template.md`로 결정 기록을 만든다.
5. 새로 생긴 의문은 `docs/questions.md`에, AI가 틀린 일은 `docs/harness.md`에 적는다.
6. `docs/status.md`의 갱신일, 상태, 다음 할 일, 체크 목록을 고친다.
7. 바꾼 파일을 알린다. 커밋은 요청받았을 때만 한다.
