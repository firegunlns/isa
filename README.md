# 行业服务助手

一个智能咨询助手应用，通过文本或语音输入咨询内容，调用后台大模型API返回结果，并支持语音朗读。

## 功能特性

### Android客户端
- 📱 现代化UI设计（Jetpack Compose）
- 💬 智能对话界面
- 🎤 语音输入（支持阿里云ASR）
- 🔊 语音朗读（支持阿里云TTS）
- 💾 聊天历史记录
- 🧠 多轮对话上下文记忆
- 🎨 深色/浅色主题切换
- 🏢 多行业模板选择
- ⚙️ 完善的设置功能

### 后端服务器
- ⚡ FastAPI高性能框架
- 🤖 支持GLM大模型API
- 📝 会话管理
- 🏢 行业模板系统
- 🔧 灵活的配置管理
- 📋 RESTful API接口

## 技术栈

### Android客户端
- 语言：Kotlin
- UI框架：Jetpack Compose
- 架构：MVVM
- 网络：Retrofit + OkHttp
- 数据库：Room
- 状态管理：StateFlow
- 语音服务：阿里云语音SDK

### 后端服务器
- 语言：Python 3.8+
- 框架：FastAPI
- ASGI服务器：Uvicorn
- AI模型：智谱GLM
- 配置管理：PyYAML
- HTTP客户端：httpx

## 项目结构

```
industry-service-assistant/
├── android-client/                 # Android客户端
│   ├── app/
│   │   ├── src/main/
│   │   │   ├── java/.../assistant/
│   │   │   │   ├── data/          # 数据层
│   │   │   │   │   ├── api/       # 网络API
│   │   │   │   │   ├── database/  # 本地数据库
│   │   │   │   │   ├── model/     # 数据模型
│   │   │   │   │   └── preferences/# 设置存储
│   │   │   │   ├── service/       # 业务服务
│   │   │   │   ├── ui/            # UI界面
│   │   │   │   │   ├── chat/      # 聊天界面
│   │   │   │   │   ├── settings/  # 设置界面
│   │   │   │   │   └── theme/     # 主题配置
│   │   │   │   └── MainActivity.kt
│   │   │   ├── res/               # 资源文件
│   │   │   └── AndroidManifest.xml
│   │   └── build.gradle.kts
│   ├── settings.gradle.kts
│   └── build.gradle.kts
│
└── backend-server/                # Python后端
    ├── app/
    │   ├── main.py               # FastAPI主应用
    │   ├── config.yaml           # 配置文件
    │   ├── config_manager.py     # 配置管理
    │   ├── models.py             # 数据模型
    │   └── services/             # 业务服务
    │       ├── llm_service.py    # LLM服务
    │       └── chat_service.py   # 聊天服务
    ├── requirements.txt          # Python依赖
    └── .env                      # 环境变量
```

## 快速开始

### 后端服务器部署

1. **安装依赖**
```bash
cd backend-server
pip install -r requirements.txt
```

2. **配置API密钥**
```bash
# 复制环境变量模板
cp .env.example .env

# 编辑.env文件，填入你的GLM API Key
# GLM_API_KEY=your_glm_api_key_here
```

或编辑`app/config.yaml`文件：
```yaml
glm:
  url: "https://open.bigmodel.cn/api/paas/v4/chat/completions"
  api_key: "your_glm_api_key_here"
  model: "glm-4"
```

3. **启动服务器**
```bash
# 方式1：使用uvicorn
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload

# 方式2：直接运行main.py
python -m app.main
```

服务器将在 `http://localhost:8000` 启动

### Android客户端构建

1. **打开项目**
```bash
# 使用Android Studio打开android-client目录
```

2. **配置本地properties**
```bash
cd android-client
cp local.properties.example local.properties
```

3. **构建APK**
```bash
# 使用Gradle构建
./gradlew assembleDebug

# 或使用Android Studio的Build菜单
```

4. **安装APK**
```bash
adb install app/build/outputs/apk/debug/app-debug.apk
```

## 配置说明

### 后端配置

**config.yaml主要配置项：**
```yaml
glm:
  url: "https://open.bigmodel.cn/api/paas/v4/chat/completions"
  api_key: "your_glm_api_key_here"
  model: "glm-4"

server:
  host: "0.0.0.0"
  port: 8000

industry_templates:
  general:
    name: "通用"
    system_prompt: "你是一个专业的智能助手..."
  # 更多行业模板...
```

**.env环境变量（优先级高于config.yaml）：**
```env
GLM_API_KEY=your_glm_api_key_here
SERVER_HOST=0.0.0.0
SERVER_PORT=8000
```

### Android配置

在App设置界面配置：
- **服务器地址**：后端API地址（如：http://192.168.1.100:8000/）
- **阿里云AccessKey**：用于语音识别和合成
- **阿里云AccessKeySecret**：对应的密钥

## API接口

### POST /chat
发送消息获取AI回复

**请求体：**
```json
{
  "message": "用户输入的问题",
  "industry": "finance",
  "session_id": "session-uuid"
}
```

**响应：**
```json
{
  "reply": "AI的回复内容",
  "success": true,
  "error": null
}
```

### GET /templates
获取所有行业模板

**响应：**
```json
{
  "templates": [
    {
      "id": "general",
      "name": "通用",
      "prompt": "系统提示词..."
    }
  ]
}
```

### GET /health
健康检查

**响应：**
```json
{
  "status": "healthy"
}
```

## 行业模板

系统预设了以下行业模板：

1. **通用** - 综合性智能助手
2. **金融** - 投资理财、银行服务
3. **法律** - 民事法律、商业法律
4. **医疗** - 健康咨询、疾病预防
5. **教育** - 学习辅导、教育规划
6. **科技** - 软件开发、AI技术
7. **房地产** - 房产投资、房屋买卖
8. **咨询** - 企业管理、战略规划

可以在`config.yaml`中自定义或修改行业模板。

## 开发说明

### 后端开发

**添加新的API接口：**
```python
@app.post("/your-endpoint")
async def your_endpoint(request: YourRequest):
    # 业务逻辑
    return response
```

**添加新的行业模板：**
在`config.yaml`的`industry_templates`部分添加新模板。

### Android开发

**添加新功能：**
1. 在相应的包下创建ViewModel
2. 创建UI组件（Screen/Composable）
3. 在Navigation中添加路由

**集成阿里云语音SDK：**
目前项目使用模拟实现，需要集成真实的阿里云语音SDK：
- 添加阿里云SDK依赖
- 替换`VoiceService.kt`中的模拟实现
- 配置正确的AccessKey

## 常见问题

**Q: 如何获取GLM API Key？**
A: 访问智谱AI官网（https://open.bigmodel.cn/）注册账号并创建API Key。

**Q: Android无法连接到后端？**
A: 检查：
1. 后端是否启动并监听正确的端口
2. 手机和电脑是否在同一网络
3. 防火墙是否阻止连接
4. 在Android设置中使用正确的服务器地址

**Q: 语音功能不工作？**
A: 需要：
1. 配置阿里云AccessKey和AccessKeySecret
2. 集成真实的阿里云语音SDK（目前使用模拟实现）
3. 授予录音权限

## 许可证

MIT License

## 联系方式

如有问题或建议，欢迎提交Issue。
