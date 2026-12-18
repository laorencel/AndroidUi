# AndroidUi UILibrary

`uilibrary` 是一个基于 AndroidX、Data Binding 和 Kotlin 的 Android UI 基础库，用于封装页面开发中的通用结构与常用功能，减少宿主项目中的重复代码。

仓库地址：[laorencel/AndroidUi](https://github.com/laorencel/AndroidUi)

当前版本：`2.2.8`

## 主要功能

- 通用 Activity/Fragment 基类
  - Kotlin：`KtActivity`、`KtFragment`、`KtCommonActivity`、`KtCommonFragment`、`KtRefreshActivity`、`KtRefreshFragment`
  - Java：`BaseActivity`、`BaseFragment`、`BaseCommonActivity`、`BaseCommonFragment`、`BaseUiActivity`、`BaseUiFragment`
- Data Binding 与 ViewModel 初始化封装。
- 通用内容布局、头部布局、底部布局和 Toolbar。
- 加载中、空数据、错误等页面状态切换。
- 基于 SmartRefreshLayout 的下拉刷新与上拉加载。
- RecyclerView 通用适配器、树形列表适配器与分页模型。
- Retrofit、RxJava、Gson 等网络和数据处理依赖封装。
- 状态栏、屏幕、权限、文件、媒体、日期、二维码等常用工具。

## 开发环境

- `minSdk 24`
- `compileSdk 33`
- Java/Kotlin JVM Target：11
- Android Gradle Plugin：8.2.1
- Kotlin：1.9.0

## 宿主项目接入

### 1. 添加 JitPack 仓库

在宿主项目的 `settings.gradle` 中添加：

```groovy
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url 'https://jitpack.io' }
    }
}
```

如果宿主项目使用 `RepositoriesMode.FAIL_ON_PROJECT_REPOS`，保留该配置，并将 JitPack 仓库放在 `dependencyResolutionManagement` 中。

### 2. 添加依赖

在宿主项目使用库的模块（通常是 `app`）的 `build.gradle` 中添加：

```groovy
dependencies {
    implementation 'com.github.laorencel:AndroidUi:2.2.8'
}
```

### 3. 启用 Data Binding

使用带 Binding 的基类时，宿主模块需要启用 Data Binding：

```groovy
android {
    buildFeatures {
        dataBinding true
    }
}
```

## 基本使用

布局文件使用 Data Binding 的 `<layout>` 作为根节点，然后继承相应基类。例如：

```kotlin
class MainActivity : KtCommonActivity<ActivityMainBinding, KtViewModel>() {
    override fun layoutID(): Int = R.layout.activity_main
}
```

根据页面需求选择基类：

- 完全自定义页面：`KtActivity` 或 `KtFragment`
- 通用页面与状态切换：`KtCommonActivity` 或 `KtCommonFragment`
- 需要下拉刷新、上拉加载：`KtRefreshActivity` 或 `KtRefreshFragment`

## 更新宿主项目依赖

1. 打开宿主项目中声明依赖的 `build.gradle`。
2. 将版本号替换为最新 Release，例如：

   ```groovy
   implementation 'com.github.laorencel:AndroidUi:2.2.8'
   ```

3. 在 Android Studio 中执行 **Sync Project with Gradle Files**。
4. 如果仍然解析到旧版本，在宿主项目目录执行：

   ```bash
   ./gradlew --refresh-dependencies
   ```

## 发布新版本（维护者）

本项目通过 GitHub 标签和 JitPack 发布。以下示例假设新版本为 `2.2.9`，发布分支为 `release_kt`。

### 1. 验证项目

```bash
./gradlew :uilibrary:build :app:assembleDebug
```

有可用 Android 设备或模拟器时，同时执行设备端测试：

```bash
./gradlew :uilibrary:connectedDebugAndroidTest
```

### 2. 提交并推送代码

```bash
git add <本次需要提交的文件>
git commit -m "fix: 修复依赖库问题"
git push origin release_kt
```

提交前使用 `git status` 检查暂存范围，避免将本地 IDE 配置等无关文件带入版本。

### 3. 创建并推送版本标签

```bash
git tag 2.2.9
git push origin 2.2.9
```

标签应指向已经推送的目标提交。正式版本发布后不要复用已有标签；后续修复请递增版本号。

### 4. 触发 JitPack 构建

1. 打开 [JitPack 项目页面](https://jitpack.io/#laorencel/AndroidUi)。
2. 点击 **Look up** 或刷新页面。
3. 在 **Releases** 中找到新版本，点击 **Get it**。
4. 等待状态变为成功；失败时点击 **Log** 查看构建日志。

也可以请求新版本的 POM 文件来触发构建：

```text
https://jitpack.io/com/github/laorencel/AndroidUi/2.2.9/AndroidUi-2.2.9.pom
```

构建成功后，将宿主项目依赖更新为：

```groovy
implementation 'com.github.laorencel:AndroidUi:2.2.9'
```

## 验证发布产物

将下面的版本号替换为刚发布的版本，检查文件是否可以正常访问：

```text
https://jitpack.io/com/github/laorencel/AndroidUi/2.2.9/AndroidUi-2.2.9.pom
https://jitpack.io/com/github/laorencel/AndroidUi/2.2.9/AndroidUi-2.2.9.aar
```

HTTP 200 表示对应产物已可下载。
