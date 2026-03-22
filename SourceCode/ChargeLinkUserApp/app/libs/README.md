# 支付宝SDK集成说明

支付宝Android SDK需要手动下载并添加到项目中，因为Maven中央仓库不提供该SDK。

## 下载步骤

1. 访问支付宝开放平台：https://opendocs.alipay.com/open/54/00y8kl
2. 下载Android版本的SDK（通常是一个ZIP文件）
3. 解压ZIP文件，找到 `alipaySdk-xxx.aar` 或 `alipaySdk-xxx.jar` 文件
4. 将该文件复制到 `app/libs/` 目录下（如果libs目录不存在，请先创建）

## 使用AAR文件（推荐）

如果下载的是AAR文件，请在 `build.gradle.kts` 中使用：

```kotlin
implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.aar"))))
```

## 使用JAR文件

如果下载的是JAR文件，请在 `build.gradle.kts` 中使用：

```kotlin
implementation(fileTree(mapOf("dir" to "libs", "include" to listOf("*.jar"))))
```

## 注意事项

- SDK版本建议使用15.8.0或更高版本
- 确保下载的是Android版本的SDK，不是Java版本的
- 下载后请检查文件大小，正常的SDK文件通常有几MB大小

