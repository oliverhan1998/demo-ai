## 项目目标

基于已有网页，实现一个功能和结构相似的全栈系统

## 技术栈

前端：Vue3 + TypeScript + Vite
后端：Spring Boot 2.x + Java 1.8
数据库：PostgreSQL 15+
缓存：Redis(可选)

## 生成文件



| 类型     | 路径               |
| -------- | ------------------ |
| 前端代码 | `front/`           |
| 后端代码 | `back/`            |
| 计划文件 | `.claude/plans/`   |
| 输出记录 | `.claude/outputs/` |
| 分步指令 | `prompt/`          |

## 全局要求

1. **禁止直接向用户提问**，必须使用 "AskUserQuestion" 工具
2. **任务完成后**，务必使用“AskUserQuestion”工具让用户确认。
3. 如果用户对结果不满意，可以提供反馈，您可以根据这些反馈进行改进并再次尝试。
4. **代码生成前**,先查看'.claude/plans'中的当前阶段计划
5. **重要决策**,先记录到'.claude/outputs/decisions/'
