# Universal Plate Input

一个现代、轻量、可主题化的 Android 原生车牌输入框架。项目吸收了三个经典方案中各自最实用的设计：

- 像 KingKeyboard 一样提供 Kotlin 友好的 API、动态键盘和主题配置；
- 像 VehicleEditText 一样可直接绑定任意普通 `EditText`；
- 借鉴 VehicleKeyboard 的多类型与按输入位置限制键位的产品思路。

本项目是独立实现，不依赖 JCenter，也没有复制三个项目的源码或图片资源。详见 [THIRD_PARTY.md](THIRD_PARTY.md)。

## 功能

- 普通蓝/黄牌、新能源、港澳入出境、警用、军用、使馆、领馆、民航类型
- 根据车牌类型和光标位置自动切换省份、字母、数字和特殊字符
- 自动过滤车牌中不用的 `I`、`O` 字母
- 绑定普通 `EditText`，也可直接在 XML 中使用 `PlateEditText`
- Kotlin/Java 友好的公开 API
- 颜色、圆角、间距、按键高度和类型切换键均可定制
- 支持选择区替换、Unicode 安全删除、物理键盘输入后的校验
- TalkBack 描述和键盘触觉反馈
- 纯 Kotlin 校验/键位引擎，方便在 ViewModel、服务端共享逻辑或单元测试
- `minSdk 21`，构建仓库仅使用 Google Maven 与 Maven Central

> 车牌规则可能随法规和业务口径变化。本库的校验用于改善输入体验，不应替代公安交管系统的最终核验。

## 引入

### 当前源码工程

```kotlin
dependencies {
    implementation(project(":plate-input"))
}
```

### GitHub/JitPack

仓库推送并创建版本标签后，可从 JitPack 引入：

```kotlin
// settings.gradle.kts
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven("https://jitpack.io")
    }
}

// app/build.gradle.kts
dependencies {
    implementation("com.github.<用户名>.<仓库名>:plate-input:0.1.0")
}
```

这是多模块仓库，因此 JitPack 坐标中包含库模块名 `plate-input`。

库模块同时配置了标准 Maven publication。本地默认坐标为 `io.github.plateinput:plate-input:0.1.0`；JitPack 构建时会使用其注入的 `GROUP` 与 `VERSION`，也可按需发布到自有 Maven 仓库。

## 快速使用

### 绑定普通 EditText

```kotlin
private lateinit var plateBinding: PlateInputBinding

override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    setContentView(R.layout.activity_main)

    val input = findViewById<EditText>(R.id.plateInput)
    plateBinding = PlateInput.bind(
        activity = this,
        editText = input,
        options = PlateInputOptions(
            initialType = PlateType.AUTO,
            onDone = { result ->
                if (result.isValid) save(result.normalized)
            },
        ),
    )
}

override fun onDestroy() {
    plateBinding.dispose()
    super.onDestroy()
}
```

绑定对象提供 `show()`、`hide()`、`setType()`、`validate()` 和 `dispose()`。键盘使用 Activity 内容根节点中的底部 View，不创建额外 Window。

### XML 零样板用法

```xml
<io.github.plateinput.PlateEditText
    xmlns:app="http://schemas.android.com/apk/res-auto"
    android:layout_width="match_parent"
    android:layout_height="wrap_content"
    android:hint="请输入车牌号"
    android:singleLine="true"
    app:plateType="civilNewEnergy" />
```

`PlateEditText` 会在挂载/卸载窗口时自动创建和释放绑定。

### 使用固定位置的键盘 View

适合已有底部面板、Fragment 或自定义布局的应用：

```kotlin
val keyboard = findViewById<PlateKeyboardView>(R.id.plateKeyboard)
val binding = PlateInput.bind(
    editText = input,
    keyboard = keyboard,
    options = PlateInputOptions(initialType = PlateType.CIVIL_STANDARD),
)
```

### 限制类型与自定义主题

```kotlin
val options = PlateInputOptions(
    initialType = PlateType.CIVIL_STANDARD,
    enabledTypes = setOf(
        PlateType.CIVIL_STANDARD,
        PlateType.CIVIL_NEW_ENERGY,
        PlateType.HONG_KONG_MACAO,
    ),
    style = PlateKeyboardStyle(
        doneKeyBackgroundColor = Color.rgb(22, 163, 74),
        cornerRadiusDp = 10f,
        keySpacingDp = 4f,
        keyHeightDp = 48f,
    ),
)
```

`PlateKeyboardView` 也支持以下 XML 属性：

- `plateKeyboardBackgroundColor`
- `plateKeyBackgroundColor`
- `plateSpecialKeyBackgroundColor`
- `plateDoneKeyBackgroundColor`
- `plateKeyTextColor`
- `plateKeyCornerRadius`
- `plateKeySpacing`
- `plateShowTypeKey`

### 只使用校验器

```kotlin
val result = PlateValidator.validate("粤BD12345")
when (result.state) {
    PlateValidationState.VALID -> println(result.detectedType)
    PlateValidationState.INCOMPLETE -> println("继续输入")
    PlateValidationState.INVALID -> println(result.message)
    PlateValidationState.EMPTY -> Unit
}
```

## 构建与测试

```bash
./gradlew testDebugUnitTest assembleDebug
./gradlew lint assembleRelease
```

示例 APK 输出在 `sample/build/outputs/apk/debug/`，AAR 输出在 `plate-input/build/outputs/aar/`。

## 设计结构

- `PlateValidator`：标准化、自动类型识别与格式校验
- `PlateKeyboardLayout`：纯 Kotlin 的位置感知键位引擎
- `PlateKeyboardView`：原生 View 渲染层
- `PlateInputBinding`：EditText、键盘、输入法和生命周期的协调器
- `PlateEditText`：自动管理绑定的 XML 组件

## 许可证

[Apache License 2.0](LICENSE)
