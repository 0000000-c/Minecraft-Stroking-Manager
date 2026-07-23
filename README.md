# ⛏️ Minecraft 备货管理系统

一个基于 Web 的 Minecraft 备货协作工具，支持多玩家实时同步管理资源清单。
## 声明

- 项目由Trae生成
## ✨ 功能特性

- **实时同步**：基于 WebSocket 实现多用户数据实时同步
- **物品认领**：认领物品后其他用户无法修改，确保分工明确
- **Minecraft 存储格式**：自动转换显示为潜影盒×箱子×组×个格式
- **快速增加**：支持 +1、+8、+64、+1728 快速增加备货数量
- **一键完成**：认领后可一键标记物品为已完成
- **材料导入**：支持从投影导出的 `materiallist.txt` 文件导入
- **在线用户列表**：实时显示所有注册用户的在线状态
- **用户管理**：管理员可创建、删除用户账号
- **账号设置**：支持修改密码、注销账户

## 🛠️ 技术栈

### 后端
- **Java 21**
- **Spring Boot 3.2**
- **Spring Data JPA**
- **H2 Database**（嵌入式）
- **WebSocket**（实时通信）
- **Spring Security** + **JWT**（认证授权）

### 前端
- **Vue 3**
- **Vite**
- **TailwindCSS 3**
- **Axios**
- **原生 WebSocket 客户端**

## 📁 项目结构

```
mcstorking/
├── backend/                 # 后端代码
│   ├── src/main/java/com/mcstorking/
│   │   ├── config/          # 配置类（WebSocket、Security、CORS）
│   │   ├── controller/      # REST API 控制器
│   │   ├── dto/             # 数据传输对象
│   │   ├── entity/          # JPA 实体类
│   │   ├── parser/          # 材料列表解析器
│   │   ├── repository/      # 数据访问层
│   │   └── service/         # 业务逻辑层
│   ├── src/main/resources/
│   │   └── application.yml  # 应用配置
│   └── pom.xml              # Maven 依赖
├── frontend/                # 前端代码
│   ├── src/
│   │   ├── components/      # Vue 组件
│   │   ├── services/        # API 和 WebSocket 服务
│   │   └── App.vue          # 主应用组件
│   ├── index.html           # HTML 入口
│   ├── package.json         # npm 依赖
│   └── vite.config.js       # Vite 配置
└── .gitignore               # Git 忽略文件
```

## 🚀 快速开始

### 环境要求

- **JDK 21+**（Minecraft 用户通常已安装）
- **Node.js 18+**

### 启动后端

```bash
cd backend
mvn spring-boot:run
```

后端服务将在 `http://localhost:8080` 启动。

### 启动前端

```bash
cd frontend
npm install
npm run dev
```

前端页面将在 `http://localhost:5173` 启动。

### 默认管理员账号

- **用户名**: `admin`
- **密码**: `admin123`

首次登录管理员账号会提示修改密码。

## 🌐 局域网部署

如需局域网内其他用户访问，请修改以下配置：

### 前端配置（vite.config.js）

```javascript
server: {
  host: '0.0.0.0',  // 监听所有接口
  port: 5173
}
```

### 访问地址

其他用户访问：`http://你的IP地址:5173`

## 📖 使用说明

### 1. 创建备货清单

登录后点击"新建备货清单"，输入清单名称即可创建。

### 2. 导入材料列表

支持从投影导出的材料列表文件导入：

```
+--------+-------+---------+-----------+
| Item   | Total | Missing | Available |
+--------+-------+---------+-----------+
| 平滑石头台阶 |  1807 |    1807 |         0 |
| 石头砖   |   256 |     256 |         0 |
+--------+-------+---------+-----------+
```

### 3. 认领物品

点击物品旁的"认领"按钮，认领后其他用户无法修改该物品的备货进度。

### 4. 修改备货数量

认领后可通过以下方式修改数量：
- 直接输入数字
- 点击 +1、+8、+64、+1728 快速增加
- 点击"完成"一键标记为已完成

### 5. 实时同步

多个用户打开同一备货清单时，数据会自动实时同步更新。

## 📐 Minecraft 存储格式转换

物品数量会自动转换为 Minecraft 存储格式：

```
T = x×潜影盒 + a×箱子 + b×组 + c

其中：
- 潜影盒 = 54 × 1728 = 93312
- 箱子 = 27 × 64 = 1728
- 组 = 64
- 个 = 1
```

示例：`1807` → `1×箱子 + 1×组 + 15`

## 🔒 权限说明

- **普通用户**：创建清单、认领物品、修改自己认领的物品
- **管理员**：除普通用户权限外，可管理所有用户账号

## 📝 API 接口

### 认证接口

| 方法 | 路径 | 说明 |
|------|------|------|
| POST | `/api/auth/register` | 用户注册 |
| POST | `/api/auth/login` | 用户登录 |
| POST | `/api/auth/change-password` | 修改密码 |
| GET | `/api/auth/users` | 获取所有用户 |
| DELETE | `/api/auth/users/{username}` | 删除用户 |

### 备货清单接口

| 方法 | 路径 | 说明 |
|------|------|------|
| GET | `/api/stockLists` | 获取所有清单 |
| POST | `/api/stockLists` | 创建清单 |
| GET | `/api/stockLists/{id}` | 获取清单详情 |
| DELETE | `/api/stockLists/{id}` | 删除清单 |
| POST | `/api/stockLists/{id}/import` | 导入材料 |
| POST | `/api/stockLists/{id}/items` | 添加物品 |
| PUT | `/api/stockLists/{id}/items/{itemId}` | 更新物品数量 |
| DELETE | `/api/stockLists/{id}/items/{itemId}` | 删除物品 |
| POST | `/api/stockLists/{id}/items/{itemId}/claim` | 认领物品 |
| POST | `/api/stockLists/{id}/items/{itemId}/unclaim` | 取消认领 |
| POST | `/api/stockLists/{id}/complete-all` | 一键完成全部 |


## 🤝 贡献

欢迎提交 Issue 和 Pull Request！