# 🚀 CodeFlow - 跨端验证码实时同步助手

![Java](https://img.shields.io/badge/Java-Spring_Boot-green.svg)
![Chrome](https://img.shields.io/badge/Chrome-Extension_V3-blue.svg)
![WebSocket](https://img.shields.io/badge/Protocol-WebSocket-orange.svg)
![License](https://img.shields.io/badge/License-MIT-lightgrey.svg)

## 📖 项目简介
在日常开发和办公中，频繁低头查看手机验证码并手动输入电脑，是一件极其打断心流的事情。
**CodeFlow** 是一个轻量级的全栈跨端同步工具。它能够将手机收到的验证码，以毫秒级的延迟精准推送到你的 PC 浏览器，并提供“一键复制”功能，彻底告别手动打字。

本项目是前后端分离的全栈实践，不仅解决了真实的痛点，还巧妙地处理了Chrome V3插件休眠、跨端网络穿透以及第三方 Webhook 伪装适配等经典工程问题。

## ✨ 核心特性
- **⚡ 毫秒级同步**：基于 WebSocket 长连接，手机收到短信的瞬间，电脑端立刻弹出桌面级系统通知。
- **🛡️ 无视前端防爬盾**：摒弃脆弱的网页 DOM 注入，采用原生剪贴板 API，完美兼容带有 Iframe 嵌套和 React/Vue 虚拟 DOM 劫持的复杂登录页。
- **🔌 7x24小时持久在线**：针对 Chrome Manifest V3 的严格休眠机制，独创了 WebSocket 心跳保活（Heartbeat）策略，告别插件掉线。
- **🧩 极简第三方适配**：后端内置多种 Adapter 路由，支持自定义 JSON 格式，也可完美“伪装”成钉钉群机器人以兼容早期版本的转发软件。

## 🏗️ 架构设计
整个系统由三个节点组成，形成一条单向的极速数据流：

`📱 手机端 (SmsForwarder)` ➔ `[HTTP POST]` ➔ `🖥️ Spring Boot 中枢` ➔ `[WebSocket]` ➔ `🧩 Chrome 插件端`

1. **消息采集层**：利用开源的安卓短信转发器抓取带有“验证码”字样的短信。
2. **中枢路由层**：Spring Boot 接收 Webhook 请求，利用正则表达式 `(?<!\d)\d{4,6}(?!\d)` 精准清洗出 4-6 位数字验证码。
3. **终端展示层**：Chrome 插件作为守护进程静默监听，收到数据后触发 Windows/Mac 原生系统通知，并提供 UI 面板供用户一键复制。

---

## 🛠️ 快速开始

### 1. 环境准备
* Java 11 / 17 及以上
* Maven 3.6+
* Chrome 或 Edge 浏览器
* 一台安卓手机（推荐安装开源软件 [SmsForwarder 备用机短信转发器](https://github.com/pppscn/SmsForwarder)）

### 2. 后端部署 (Spring Boot)
1.克隆本项目到本地：

2.使用 IDEA 打开 code-flow-backend 目录。

3.启动 CodeFlowBackendApplication。(默认端口为 8080，请确保你的电脑防火墙已放行该端口)

### 3.插件安装
1.打开 Chrome 浏览器，地址栏输入 chrome://extensions/。

2.开启页面右上角的 “开发者模式”。

3.点击 “加载已解压的扩展程序”，选择项目中的 code-flow-extension 文件夹。

4.重要配置：使用文本编辑器打开插件目录下的 background.js，将其中的 WebSocket 连接地址修改为你电脑真实的局域网 IP

5.保存文件后，在扩展程序页面点击对应卡片的刷新按钮（↻）。

### 4.手机端配置

1.确保手机和电脑在同一局域网下。

2.在 App 中新建 “发送通道”，选择 Webhook（或使用钉钉机器人兼容模式）。

3.接口地址填入： http://<你的局域网IP>:8080/api/webhook/receive

4.请求方法选 POST，Body 报文模板配置为：
{
"clientId": "test-macbook",
"content": "[短信内容]"
}

5.新增转发规则，匹配条件设置为包含 验证码，绑定刚刚创建的通道。发送测试，体验丝滑同步！