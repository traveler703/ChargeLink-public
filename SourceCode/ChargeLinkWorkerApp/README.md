# 电动车智能充换电系统 App（维修人员版）

这是一个基于 Android Jetpack Compose 开发的维修人员移动应用，用于管理充换电站点的维修工单。

## 项目结构

```
app/
├── src/main/
│   ├── java/com/chargelink/worker/
│   │   ├── MainActivity.kt          # 主 Activity
│   │   ├── MainViewModel.kt         # 主 ViewModel
│   │   ├── data/
│   │   │   ├── models/              # 数据模型
│   │   │   │   ├── Station.kt
│   │   │   │   ├── WorkOrder.kt
│   │   │   │   ├── UserProfile.kt
│   │   │   │   └── MaintenanceRecord.kt
│   │   └── ui/
│   │       ├── theme/               # 主题配置
│   │       │   ├── Color.kt
│   │       │   ├── Theme.kt
│   │       │   └── Type.kt
│   │       ├── home/                # 主页界面
│   │       │   ├── HomePage.kt
│   │       │   └── components/
│   │       │       ├── StationMap.kt
│   │       │       ├── StationList.kt
│   │       │       └── StationWorkOrdersDialog.kt
│   │       ├── workorder/           # 工单界面
│   │       │   ├── WorkOrdersPage.kt
│   │       │   ├── WorkOrderCard.kt
│   │       │   └── WorkOrderDetail.kt
│   │       └── profile/             # 我的界面
│   │           └── ProfilePage.kt
│   ├── res/
│   │   └── values/
│   │       ├── strings.xml          # 字符串资源
│   │       └── themes.xml           # 主题资源
│   └── AndroidManifest.xml
└── build.gradle.kts
```

## 功能特性

### 1. 主页
- **地图视图**：在地图上显示待维修的充换电站点，用红色感叹号标识
- **列表视图**：以卡片形式展示待维修站点
- 点击站点可查看该站点的所有维修工单

### 2. 工单
- **待处理/已处理**：通过标签页切换查看不同状态的工单
- **筛选功能**：按设备类型（充电桩、充电柜、电池）筛选
- **排序功能**：按截止时间、距离远近、工单金额排序
- **工单详情**：
  - 显示站点信息、设备信息、故障描述、时间信息
  - 三个操作按钮：
    - 绿色"维修成功"：标记工单为维修成功
    - 红色"维修失败"：标记工单为维修失败
    - 黄色"需要零部件"：申请零部件，需要输入零部件信息

### 3. 我的
- **个人信息**：查看和编辑姓名、电话、邮箱等信息
- **维修历史**：按月查看维修记录和收入统计

## 技术栈

- **Kotlin**：主要编程语言
- **Jetpack Compose**：现代 Android UI 工具包
- **Material Design 3**：UI 设计规范
- **ViewModel + StateFlow**：状态管理
- **MVVM 架构**：项目架构模式

## 开发环境要求

- Android Studio Hedgehog | 2023.1.1 或更高版本
- JDK 17
- Android SDK 24+ (最低支持 Android 7.0)
- Gradle 8.2+

## 构建和运行

1. 克隆项目到本地
2. 使用 Android Studio 打开项目
3. 等待 Gradle 同步完成
4. 连接 Android 设备或启动模拟器
5. 点击运行按钮或使用快捷键 `Shift+F10`

## 项目特点

- ✅ 完全使用 Jetpack Compose 构建，代码简洁现代
- ✅ 遵循 Material Design 3 设计规范
- ✅ 使用 MVVM 架构，代码结构清晰
- ✅ 响应式 UI，适配不同屏幕尺寸
- ✅ 使用 Mock 数据，无需后端即可运行

## 后续开发计划

- [ ] 接入真实后端 API
- [ ] 集成地图 SDK（如高德地图、百度地图）
- [ ] 添加推送通知功能
- [ ] 添加图片上传功能
- [ ] 优化性能和用户体验

## 许可证

本项目仅供学习和参考使用。

