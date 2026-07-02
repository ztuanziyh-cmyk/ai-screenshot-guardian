# 这能点吗

英文仓库名：`ai-screenshot-guardian`

“这能点吗”是一个面向老人和普通用户的 Android AI 应用。用户可以拍照或上传手机截图、照片，应用用中文解释画面内容，帮助用户判断页面想让自己做什么、哪里可能有风险、下一步应该怎么处理。

当前仓库包含项目规划文档、Codex skills，以及一个可在 Android Studio 打开的 Android Kotlin + Jetpack Compose mock MVP 工程。

## 产品目标

- 用简单中文解释陌生页面、弹窗、短信截图、支付提示、权限请求、广告诱导页等内容。
- 帮用户识别可疑链接、转账诱导、隐私权限、误导按钮、假客服、假中奖、恐吓式文案等常见风险。
- 给出保守、可执行的下一步建议。
- 对不确定的内容明确说“不确定”，避免假装确定。

## MVP 范围

第一版只做：

- 拍照
- 上传截图或照片
- mock 分析结果
- 结果展示
- 本地历史记录
- 清除历史
- 隐私说明

当前工程阶段中，“拍照”和“上传截图或照片”入口先直接进入 mock 分析结果页，不接真实相机、相册选择器、上传接口或 AI 后端。

第一版不做：

- 账号
- 支付
- 订阅
- 后台监听短信
- 自动读取通知
- 自动点击
- 读取通讯录
- 家庭群组

## 用户文案原则

App 面向用户的所有文案必须是中文。界面不使用英文按钮、英文状态、英文错误提示或英文占位文字。必要的技术词要改写成普通用户能理解的中文。

## 风险等级

分析结果只能使用以下风险等级：

- 低风险
- 中风险
- 高风险
- 无法判断

## 分析结果字段

每次分析必须包含：

- 这是什么
- 它想让你做什么
- 需要小心的地方
- 建议怎么做
- 不建议做什么
- 不确定的地方

## 产品边界

应用不能替用户做金融、法律、医疗等最终判断。涉及转账、借贷、合同、诉讼、用药、诊断、急救等内容时，只能提醒风险、建议核实，并建议联系可信家人、官方机构或专业人士。

## 隐私原则

- 不默认保存原图。
- 不打印敏感日志。
- 不硬编码 API Key。
- 不自动上传任何非用户主动选择的图片。
- 历史记录默认只保存必要的文字摘要和风险等级。
- 用户必须能清除本地历史记录。

## 规划文档

- [产品规划](docs/product-plan.md)
- [MVP 范围](docs/mvp-scope.md)
- [API 契约](docs/api-contract.md)

## Android 工程

用 Android Studio 打开仓库根目录，等待 Gradle 同步完成，然后运行 `app` 配置即可。

主要入口：

- `settings.gradle.kts`
- `build.gradle.kts`
- `app/build.gradle.kts`
- `app/src/main/AndroidManifest.xml`
- `app/src/main/java/com/example/aiscreenshotguardian/MainActivity.kt`

## Codex Skills

- `.agents/skills/mvp-scope-guard/SKILL.md`
- `.agents/skills/chinese-elder-friendly-ui/SKILL.md`
- `.agents/skills/screenshot-photo-risk-analysis/SKILL.md`
- `.agents/skills/privacy-first-android/SKILL.md`
- `.agents/skills/android-compose-mvp/SKILL.md`
