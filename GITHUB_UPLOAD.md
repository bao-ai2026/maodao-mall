# GitHub上传指南

## 项目已准备好上传

项目已经完成Git初始化和本地提交，现在需要推送到GitHub远程仓库。

## 当前状态

- ✅ Git仓库已初始化
- ✅ 用户信息已配置（fb.guan）
- ✅ dev分支已创建
- ✅ 代码已提交到本地仓库
- ⏳ 等待推送到GitHub远程仓库

## 推送步骤

### 方法一：使用GitHub CLI（推荐）

1. **安装GitHub CLI**
   - Windows: `winget install GitHub.cli`
   - 或从 https://cli.github.com/ 下载

2. **登录GitHub**
   ```bash
   gh auth login
   ```

3. **推送代码**
   ```bash
   git push -u origin dev
   ```

### 方法二：使用Personal Access Token

1. **创建Personal Access Token**
   - 访问：https://github.com/settings/tokens
   - 点击 "Generate new token (classic)"
   - 勾选 `repo` 权限
   - 生成并复制token

2. **推送代码**
   ```bash
   git push -u origin dev
   ```
   - Username: bao-ai2026
   - Password: [粘贴你的token]

### 方法三：使用SSH密钥

1. **生成SSH密钥**
   ```bash
   ssh-keygen -t ed25519 -C "fb.guan@maodao-mall.com"
   ```

2. **添加SSH密钥到GitHub**
   - 复制 `~/.ssh/id_ed25519.pub` 内容
   - 访问：https://github.com/settings/keys
   - 点击 "New SSH key"，粘贴内容

3. **修改远程仓库URL**
   ```bash
   git remote set-url origin git@github.com:bao-ai2026/maodao-mall.git
   ```

4. **推送代码**
   ```bash
   git push -u origin dev
   ```

### 方法四：使用Git Credential Manager

1. **安装Git Credential Manager**
   - Windows: 已随Git安装
   - 或从 https://github.com/GitCredentialManager/git-credential-manager 下载

2. **推送代码**
   ```bash
   git push -u origin dev
   ```
   - 会弹出GitHub登录窗口
   - 输入用户名和密码/token

## 仓库信息

- **仓库地址**: https://github.com/bao-ai2026/maodao-mall.git
- **分支**: dev
- **开发者**: fb.guan
- **提交信息**: feat: init maodao-mall project

## 提交内容

- 63个文件
- 5895行代码
- 包含：
  - Spring Boot后端完整代码
  - Vue3前端完整代码
  - 数据库初始化脚本
  - 部署文档
  - 配置模板

## 验证推送成功

推送成功后，访问：
https://github.com/bao-ai2026/maodao-mall

应该能看到：
- dev分支
- 所有项目文件
- 提交记录

## 后续操作

推送成功后，建议：

1. **创建README**
   - 在GitHub上编辑README.md
   - 添加项目介绍、截图等

2. **设置默认分支**
   - Settings → Branches → Default branch
   - 设置为dev

3. **添加分支保护**
   - Settings → Branches → Add rule
   - 保护dev和main分支

4. **创建Pull Request模板**
   - 创建 .github/pull_request_template.md

## 常见问题

### Q: 推送时提示"fatal: unable to access"
A: 检查网络连接，或使用代理

### Q: 推送时提示"fatal: Authentication failed"
A: 使用Personal Access Token而不是密码

### Q: 推送速度很慢
A: 文件较多，耐心等待，或使用代理

## 需要帮助？

如果遇到问题，请提供：
1. 错误信息截图
2. Git版本 (`git --version`)
3. 操作系统版本
