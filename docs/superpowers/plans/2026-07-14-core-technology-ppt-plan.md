# 核心技术讲解 PPT Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 将现有新技术应用 PPT 扩展为 11 页，只深入讲解 Spring Boot 3、MyBatis + MySQL、Chart.js 三项核心技术。

**Architecture:** 复用现有 PPT 作为唯一视觉模板，保留封面、颜色、字体、页脚和页码。通过 WPS 演示 COM 接口复制现有内容页并替换文本，使用项目源码核对类名、路径、表名和数据链路，完成后逐页导出 PNG 进行视觉检查。

**Tech Stack:** WPS 演示、PowerPoint PPTX、Spring Boot 3.5.15、MyBatis、MySQL、Chart.js

---

### Task 1: 备份与内容核对

**Files:**
- Modify: `C:/Users/lenovo/Desktop/24001020509王熙/24001020509 王熙 慢性病饮食推荐助手/新技术文档/慢性病饮食助手-新技术应用说明.pptx`
- Read: `src/main/java/**`
- Read: `src/main/resources/templates/**`

- [ ] 复制当前 PPT 为带时间标记的备份文件。
- [ ] 核对 Spring Boot 分层类、拦截器、Mapper、健康指标模板与 Chart.js 配置。
- [ ] 整理 11 页最终标题和正文，确保只设置三项核心技术章节。

### Task 2: 扩展并重写演示文稿

**Files:**
- Modify: `C:/Users/lenovo/Desktop/24001020509王熙/24001020509 王熙 慢性病饮食推荐助手/新技术文档/慢性病饮食助手-新技术应用说明.pptx`

- [ ] 保留封面并确认项目名称、姓名、学号、指导教师完整。
- [ ] 将内容页调整为 10 页，形成总计 11 页的完整结构。
- [ ] 重写 Spring Boot 3 三页内容：选型、分层架构、请求与权限流程。
- [ ] 重写 MyBatis + MySQL 三页内容：选型、对象映射、数据隔离。
- [ ] 重写 Chart.js 两页内容：绘图原理、完整数据链路。
- [ ] 重写技术总览和总结页，统一页码与页脚。

### Task 3: WPS 视觉验证与同步

**Files:**
- Verify: `C:/Users/lenovo/Desktop/24001020509王熙/24001020509 王熙 慢性病饮食推荐助手/新技术文档/慢性病饮食助手-新技术应用说明.pptx`
- Update: `docs/慢性病饮食助手-新技术应用说明.pptx`

- [ ] 使用 WPS 逐页导出 1600x900 PNG。
- [ ] 检查标题换行、正文截断、对象重叠、页码和封面信息。
- [ ] 修正所有视觉问题并重新导出受影响页面。
- [ ] 将最终文件同步到项目 `docs` 目录。
- [ ] 使用 WPS 打开最终桌面文件供用户查看。
