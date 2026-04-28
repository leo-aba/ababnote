# 更新日志

## [1.8.0] - 2026-04-02

### 本次修改
- ✅ 移除底部工具栏
- ✅ 右上角新增设置按钮
- ✅ 设置功能改为点击右上角按钮后弹出
- ✅ 修复透明度滑块不可用的问题
- ✅ 设置按钮改为齿轮状图标
- ✅ 颜色切换改为弹层内直接点击按钮切换
- ✅ 新增始终置顶开关

### 主要改动
- [src/main/java/com/stickynotes/ui/NoteFrame.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\ui\NoteFrame.java): 删除底部工具栏及相关逻辑
- [src/main/java/com/stickynotes/ui/NoteFrame.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\ui\NoteFrame.java): 在右上角新增齿轮设置按钮
- [src/main/java/com/stickynotes/ui/NoteFrame.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\ui\NoteFrame.java): 将透明度调节改为弹出层中的可交互滑块
- [src/main/java/com/stickynotes/ui/NoteFrame.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\ui\NoteFrame.java): 将颜色切换改为弹出层中的快捷颜色按钮
- [src/main/java/com/stickynotes/model/Note.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\model\Note.java): 新增始终置顶状态字段并参与持久化
- [src/main/java/com/stickynotes/ui/NoteFrame.java](E:\IDEA\ababNote\src\main\java\com\stickynotes\ui\NoteFrame.java): 在设置面板中新增始终置顶开关，并恢复保存状态
- [CHANGELOG.md](E:\IDEA\ababNote\CHANGELOG.md): 记录本次界面和交互调整

---

## [1.7.0] - 2026-03-24 20:30

### 新增功能
- ✅ 工具栏移到窗口底部
- ✅ 工具栏淡入淡出动画效果
- ✅ 鼠标进入窗口工具栏立即显示
- ✅ 鼠标移出窗口工具栏立即消失
- ✅ 菜单颜色与当前颜色一致
- ✅ 所有菜单透明度一致
- ✅ 三级具体颜色选项显示对应颜色

### 主要改动
- `NoteFrame.java`: 工具栏移至底部（BorderLayout.SOUTH）
- `NoteFrame.java`: 添加淡入淡出动画计时器
- `NoteFrame.java`: 工具栏背景与主面板颜色同步
- `NoteFrame.java`: 所有菜单项设置为不透明
- `NoteFrame.java`: 三级菜单项背景显示对应颜色

---

## [1.6.0] - 2026-03-23 20:30

### 新增功能
- ✅ 窗口位置和大小自动保存，下次打开恢复原样
- ✅ 添加隐藏的工具栏，鼠标悬停时显示
- ✅ 透明度调节滑块（30% - 100%）
- ✅ 多级颜色选择菜单（暖色、冷色、绿色、粉色系列）
- ✅ 窗口位置、大小、透明度、颜色都自动保存
- ✅ 更新日志时间精确到分

### 主要改动
- `Note.java`: 添加 `opacity` 透明度字段
- `Note.java`: 修改默认窗口大小为 200x150
- `NoteFrame.java`: 完全重写，添加工具栏和自动保存功能
- 工具栏包含：透明度滑块、颜色选择按钮
- 颜色菜单分为 4 个系列，每个系列 5 种颜色
- 拖动或调整窗口后自动保存所有设置

---

## [1.5.0] - 2026-03-23

### 更新日志
- ✅ 创建 CHANGELOG.md 文件
- ✅ 记录所有历史版本改动
- ✅ 便于后续开发和版本管理

### 主要改动
- 新增 CHANGELOG.md 文件

---

## [1.4.0] - 2026-03-21

### 打包发布
- ✅ 使用 Maven 打包 JAR 文件
- ✅ 使用 jpackage 生成独立 EXE 文件
- ✅ 打包为 app-image 类型（包含完整 JRE）
- ✅ 可以独立运行，无需安装 JDK
- ✅ 支持分发到其他电脑

### 主要改动
- 生成 `StickyNotes/` 文件夹，包含：
  - `StickyNotes.exe` - 主程序
  - `app/` - 应用文件
  - `runtime/` - JRE 运行时环境
- Vendor 设置为 "abab"

---

## [1.3.0] - 2026-03-21

### 增强版本
- ✅ 支持自由拖动窗口
- ✅ 支持右下角拖动调整窗口大小
- ✅ 修复输入时背景重影问题
- ✅ 设置最小窗口尺寸（150x100）
- ✅ 鼠标悬停在调整区域时显示调整光标

### 主要改动
- `NoteFrame.java`: 添加鼠标监听器实现拖动和调整大小
- `NoteFrame.java`: 设置文本区域和滚动面板为透明
- 添加 `setMinimumSize()` 限制最小窗口尺寸

---

## [1.2.0] - 2026-03-21

### 简化版本
- ✅ 移除所有复杂功能（工具栏、新建/删除按钮、便签列表）
- ✅ 窗口大小改为 200x150（原来的四分之一）
- ✅ 右上角添加 × 退出按钮
- ✅ 直接显示文本区域，点击即可输入
- ✅ 点击窗口外区域自动保存
- ✅ 添加 `java.util.List` 显式导入修复编译错误

### 主要改动
- `NoteFrame.java`: 完全重写 UI，简化为单文本区域
- 移除系统托盘功能
- 移除便签列表管理
- 添加焦点丢失事件自动保存

---

## [1.1.0] - 2026-03-21

### 新增功能
- ✅ 窗口初始位置设置为桌面右上角
- ✅ 窗口半透明效果（85% 透明度）
- ✅ 修复了窗口装饰与透明度的冲突问题
- ✅ 添加了空值检查以避免图标加载错误

### 主要改动
- `NoteFrame.java`: 添加 `setUndecorated(true)` 和 `setOpacity(0.85f)`
- `NoteFrame.java`: 添加空值检查处理系统托盘图标加载

---

## [1.0.0] - 2026-03-21

### 初始版本
- 基于 Java 21 + Swing + JSON 存储的便签应用
- 使用 Gson 进行 JSON 处理
- 使用 FlatLaf 作为现代 UI 主题
- 支持便签的创建、编辑、删除
- 支持多种颜色主题
- 系统托盘支持
- 数据自动保存到 notes/ 目录
