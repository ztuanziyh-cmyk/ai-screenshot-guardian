# API 契约

当前 MVP 使用本地 mock 分析结果，不接真实后端或 AI API。本文件定义未来接入真实分析服务时的数据结构边界，后续实现 UI、存储和测试时也应按此结构组织数据。

## 分析请求

```json
{
  "requestId": "local-uuid",
  "sourceType": "camera",
  "imageMimeType": "image/jpeg",
  "userLocale": "zh-CN",
  "createdAt": "2026-07-02T10:00:00Z"
}
```

字段说明：

- `requestId`：本地生成的请求 ID。
- `sourceType`：只能是 `camera` 或 `gallery`。
- `imageMimeType`：图片 MIME 类型，例如 `image/jpeg`、`image/png`。
- `userLocale`：MVP 固定为 `zh-CN`。
- `createdAt`：创建时间，使用 ISO 8601 字符串。

隐私限制：

- 请求结构不包含通讯录、短信、通知、定位、设备通讯录名称等信息。
- 不自动附带任何非用户主动选择的图片。
- 不上传历史记录。
- 不上传原图，除非未来真实分析服务明确需要，且用户主动触发、隐私说明已更新。

## 分析响应

```json
{
  "requestId": "local-uuid",
  "riskLevel": "中风险",
  "summary": "这个页面像是在引导你点击链接并输入个人信息。",
  "whatItIs": "这看起来是一张手机页面截图，内容像是活动领取或账号提醒。",
  "whatItWantsYouToDo": "它可能想让你点击按钮，进入下一步页面并填写信息。",
  "thingsToBeCarefulAbout": [
    "页面里有陌生链接或不清楚来源的按钮。",
    "如果下一步要求输入验证码、密码或银行卡信息，需要特别小心。"
  ],
  "recommendedAction": [
    "先不要急着点击。",
    "从官方 App 或官方客服电话核实这件事。",
    "可以把截图发给可信家人一起确认。"
  ],
  "notRecommendedAction": [
    "不要在陌生页面输入验证码。",
    "不要直接转账。",
    "不要把银行卡号、密码发给对方。"
  ],
  "uncertainties": [
    "截图没有显示完整网址，所以不能确认来源。",
    "图片只显示了部分页面，无法判断后续会要求什么。"
  ],
  "createdAt": "2026-07-02T10:00:05Z"
}
```

## 风险等级枚举

`riskLevel` 只能使用：

- `低风险`
- `中风险`
- `高风险`
- `无法判断`

禁止使用：

- 安全
- 危险
- 极高风险
- unknown
- low
- medium
- high
- unsure

## 必填字段

所有分析响应必须包含：

- `requestId`
- `riskLevel`
- `summary`
- `whatItIs`
- `whatItWantsYouToDo`
- `thingsToBeCarefulAbout`
- `recommendedAction`
- `notRecommendedAction`
- `uncertainties`
- `createdAt`

即使无法判断，也必须返回完整字段。无法判断时，字段应解释“为什么无法判断”和“用户可以补充什么”。

## 本地历史记录模型

```json
{
  "id": "history-uuid",
  "createdAt": "2026-07-02T10:00:05Z",
  "sourceType": "gallery",
  "riskLevel": "高风险",
  "summary": "这个页面可能在诱导你转账或输入验证码。",
  "analysis": {
    "whatItIs": "这是一张聊天或网页截图。",
    "whatItWantsYouToDo": "它想让你按提示继续操作。",
    "thingsToBeCarefulAbout": [],
    "recommendedAction": [],
    "notRecommendedAction": [],
    "uncertainties": []
  },
  "originalImageSaved": false
}
```

历史记录默认不保存原图。`originalImageSaved` 在 MVP 中应始终为 `false`。

## Mock 数据要求

MVP 至少准备四组 mock：

- 低风险：普通系统设置或无敏感操作页面。
- 中风险：陌生链接、广告领取、权限请求或营销页面。
- 高风险：转账、验证码、屏幕共享、远程协助、中奖返利、假客服等页面。
- 无法判断：模糊图片、内容过少、只有局部按钮、无法看清文字。

mock 数据必须使用中文，并符合本文件响应结构。

## 错误状态

错误状态也必须使用中文：

- 图片无法读取：`这张图片暂时无法读取，请换一张清晰的图片再试。`
- 图片太模糊：`图片有些模糊，我看不清关键文字。请重新拍一张更清楚的。`
- 分析失败：`这次没有分析成功，请稍后再试。`
- 无权限：`需要你允许使用相机，才能拍照分析。`

错误提示不能包含堆栈、异常类名、HTTP 状态码或英文技术细节。
