3-Block Compose 는 AutoJs6 스크립트에서 Jetpack Compose 와 Material 3 화면을 쓸 수 있게 합니다. 스크립트가 `compose` 로 화면을 선언하면 플러그인이 이를 UI 모드 페이지, 플로팅 창, 대화상자로 렌더링합니다. 비주얼 디자이너와 구성 요소 갤러리도 있으며 아이콘으로 엽니다.

### 시작하기

1. AutoJs6 플러그인 센터에서 이 플러그인이 활성화되어 있는지 확인합니다.
2. 아이콘으로 3-Block Compose 를 열고 + 버튼 "새 프로젝트" 를 누르거나, 메뉴에서 "스크립트 또는 zip 가져오기" 를 선택합니다.
3. 캔버스나 "개요" 에서 노드를 선택해 "속성" 페이지에서 수정하고, 다 되면 "저장" 을 누릅니다.
4. 편집 페이지 메뉴에서 "AutoJs6에서 실행" 을 선택해 스크립트를 실행하거나, "AutoJs6 편집기에서 열기" 를 선택해 이어서 작성합니다.

### 주요 기능

- **Material 3 구성 요소**: 텍스트, 버튼, 입력란, 목록, 내비게이션, 메뉴, 날짜 선택 등을 제공하며 상태, 이벤트, 수정자 체인을 지원합니다.
- **여러 표시 방식**: `compose.mount` 는 UI 모드 페이지를, `compose.floaty` 는 플로팅 창을, `compose.dialog` 는 대화상자를 표시하고, `compose.attach` 는 XML 레이아웃에 넣습니다.
- **비주얼 디자이너**: JavaScript, TSX, "UI (XML)" 프로젝트를 편집하며 캔버스와 "개요", "속성", "상태", "콘솔" 페이지를 제공하고 편집 중에 "검증 결과" 를 표시합니다.
- **조작 미리보기**: "조작 미리보기" 를 켜면 JavaScript 프로젝트는 플러그인 안의 제한된 샌드박스에서 실행됩니다. "UI (XML)" 프로젝트는 처음에 확인을 거친 뒤 AutoJs6 에서 실제로 실행됩니다.
- **구성 요소 갤러리**: "구성 요소 갤러리" 는 범주별로 구성 요소의 미리 보기와 스크립트를 보여 주며 "스크립트 복사" 와 "AutoJs6에서 실행" 을 할 수 있습니다.
- **편집기 연동**: AutoJs6 편집기 메뉴의 "3-Block Compose 디자이너에서 열기" 로 현재 스크립트를 바로 편집하며, 저장한 뒤 편집기로 돌아가면 변경 내용이 불러와집니다.
- **프로젝트 관리**: 스크립트, zip, 폴더를 가져오고 "파일로 내보내기" 를 하거나 "AutoJs6 스크립트 폴더로 가져오기" 로 AutoJs6 에 넘길 수 있습니다.

### 스크립트에서 사용하기

UI 모드 스크립트는 `compose.state` 로 상태를 두고 렌더링 함수를 `compose.mount` 에 넘깁니다. 상태가 바뀌면 화면이 자동으로 갱신됩니다:

```js
'ui';

let count = compose.state(0);
compose.mount(function () {
    return compose.Column({padding: 16},
        compose.Text({key: 'count', text: 'Count: ' + count.value}),
        compose.Button({key: 'increment', onClick: function () {
            count.value++;
        }}, 'Increment'));
});
```

- UI 모드가 아닌 스크립트는 AutoJs6 에 플로팅 창 권한을 준 뒤 `compose.floaty` 로 플로팅 창을 만들 수 있습니다. 권한이 없으면 `PERMISSION_REQUIRED` 를 보고하며 권한 페이지를 자동으로 열지 않습니다.
- `.tsx` 파일에서는 TSX 태그로 화면을 작성할 수 있으며 TypeScript Engine 플러그인이 필요합니다. 일반 `.js` 스크립트에는 필요하지 않습니다.
- Bun 에서는 Bun Runtime 플러그인의 설정 페이지에서 `ui.compose` 를 켠 뒤 `host.compose` 를 사용합니다.

### 요구 사항

- Android 7.0 이상, AutoJs6 6.8.0 이상.
- 디자이너의 TSX 프로젝트에는 TypeScript Engine 0.7.0 이상이 필요하며, 없으면 읽기 전용 소스로 열립니다.
- 조작 미리보기에서 JavaScript 프로젝트를 실행하려면 Android 8.0 이상이 필요합니다. "UI (XML)" 프로젝트의 조작 미리보기에는 Android 13 이상이 필요하며, 캔버스의 입력란은 Android 15 부터 키보드 입력을 받습니다.
- 디자이너는 AutoJs6 가 없어도 프로젝트를 편집할 수 있습니다. 실행, AutoJs6 편집기에서 열기, 레이아웃 미리 보기에는 AutoJs6 가 설치되어 있어야 합니다.

### 자주 묻는 질문

**`compose` 호출 시 오류가 발생하는 이유**

`compose` 는 AutoJs6 가 제공하고 렌더링은 이 플러그인이 맡습니다. 이 플러그인이 설치되지 않았거나, 꺼져 있거나, AutoJs6 와 호환되지 않으면 호출 시 오류가 발생합니다. 플러그인 센터에서 이 플러그인을 활성화하거나 업데이트한 뒤 스크립트를 다시 실행하거나, 먼저 `compose.isAvailable()` 로 확인하세요.

**마운트할 때 UI 모드가 필요하다고 표시되는 경우**

`compose.mount` 는 UI 모드 스크립트에서만 쓸 수 있습니다. 스크립트 맨 앞에 `'ui';` 를 추가하세요. UI 모드가 아닌 스크립트는 대신 `compose.floaty` 나 `compose.dialog` 를 쓸 수 있습니다.

**디자이너가 스크립트를 실행하는 경우**

편집 중에는 스크립트를 분석해 플러그인 자체의 렌더러로 미리 보기만 하며 이벤트 처리기는 실행되지 않습니다. "조작 미리보기" 를 켜면 JavaScript 프로젝트는 compose, console, toast, 타이머만 쓸 수 있는 샌드박스에서 실행되고, 한 번의 실행이 약 3 초를 넘으면 중지됩니다. "UI (XML)" 프로젝트는 AutoJs6 가 전부 실행하므로 파일, 네트워크 접근 같은 부작용이 실제로 일어납니다.

**디자이너가 일부 스크립트를 열지 않는 이유**

디자이너는 최상위의 `compose.state` 선언과 하나뿐인 `compose.mount`, `compose.floaty` 또는 `compose.dialog` 호출만 인식하고 다른 문장은 그대로 둡니다. 여러 번 마운트하거나 루트가 compose 구성 요소가 아닌 경우처럼 캔버스에 대응할 수 없는 구조는 행과 열을 알려 주며 거부됩니다.

**패키징된 앱에서 이 플러그인을 쓰는 경우**

패키징된 앱도 실행할 때 기기에 호환되는 3-Block Compose 가 설치되고 활성화되어 있어야 하며, 활성화 상태는 그 앱별로 따로 기록됩니다.

전체 API 는 [AutoJs6 문서 > 3-Block Compose](https://supermonster003.github.io/AutoJs6-Documentation/#/compose) 를, 디자이너 사용법은 [AutoJs6 문서 > 3-Block Compose 디자이너](https://supermonster003.github.io/AutoJs6-Documentation/#/composeDesigner) 를, 기타 정보는 [프로젝트 홈페이지](https://github.com/SuperMonster003/AutoJs6-Plugin-Three-Block-Compose) 를 참고하세요.
