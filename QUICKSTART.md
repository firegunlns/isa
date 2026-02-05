# 快速启动指南

## 后端服务器启动

### 前置要求
- Python 3.8+
- GLM API Key（从智谱AI官网获取）

### 启动步骤

1. **安装依赖**
```bash
cd backend-server
pip install -r requirements.txt
```

2. **配置API密钥**
```bash
# 方式1：使用.env文件
cp .env.example .env
# 编辑.env文件，填入GLM_API_KEY

# 方式2：直接编辑config.yaml
vim app/config.yaml
# 修改 glm.api_key 的值
```

3. **启动服务器**
```bash
# 方式1：使用启动脚本
python run.py

# 方式2：使用uvicorn
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload

# 方式3：使用Docker
docker-compose up -d
```

4. **验证服务**
访问 http://localhost:8000/docs 查看API文档

## Android客户端构建

### 前置要求
- Android Studio Arctic Fox 或更高版本
- JDK 17
- Android SDK（API 26+）

### 构建步骤

1. **打开项目**
```
启动Android Studio -> Open -> 选择 android-client 目录
```

2. **等待Gradle同步**
首次打开需要等待Gradle同步完成

3. **配置服务器地址**
```
在app/build.gradle.kts中修改BASE_URL
或在应用启动后在设置中配置
```

4. **构建APK**
```
Build -> Generate Signed Bundle / APK -> APK -> Release/Debug
```

5. **安装到设备**
```bash
# 通过ADB安装
adb install app/build/outputs/apk/debug/app-debug.apk

# 或直接在Android Studio中点击Run按钮
```

## 配置说明

### 后端配置

**必需配置：**
- GLM_API_KEY：智谱AI的API密钥

**可选配置：**
- SERVER_HOST：服务器监听地址（默认0.0.0.0）
- SERVER_PORT：服务器端口（默认8000）

**配置优先级：** .env > config.yaml

### Android配置

在应用设置中配置：
- 服务器地址：http://your-server-ip:8000/
- 阿里云AccessKey：用于语音功能
- 阿里云AccessKeySecret：用于语音功能

**注意：** 语音功能需要集成真实的阿里云语音SDK，当前为模拟实现。

## 测试

### 测试后端API

```bash
# 测试健康检查
curl http://localhost:8000/health

# 测试聊天接口
curl -X POST http://localhost:8000/chat \
  -H "Content-Type: application/json" \
  -d '{
    "message": "你好",
    "industry": "general",
    "session_id": "test-123"
  }'

# 获取行业模板
curl http://localhost:8000/templates
```

### 测试Android客户端

1. 确保手机和电脑在同一网络
2. 在Android设置中配置正确的服务器地址
3. 发送测试消息
4. 检查AI回复是否正常

## 常见问题

**Q: 后端启动失败？**
A: 检查Python版本和依赖是否正确安装

**Q: 无法获取GLM回复？**
A: 确认GLM API Key是否正确配置

**Q: Android无法连接后端？**
A: 检查：
- 后端是否启动
- 手机和电脑是否在同一网络
- 防火墙是否阻止连接
- 服务器地址是否正确

**Q: 语音功能不工作？**
A: 当前为模拟实现，需要集成真实的阿里云语音SDK

## 开发模式

### 后端开发模式
```bash
python run_dev.py
# 自动重载，方便开发调试
```

### Android开发模式
使用Android Studio的Run按钮，支持热重载和调试

## 生产部署

### 后端
```bash
# 使用Gunicorn
gunicorn app.main:app -w 4 -k uvicorn.workers.UvicornWorker -b 0.0.0.0:8000

# 或使用Docker
docker build -t industry-service-assistant .
docker run -p 8000:8000 -e GLM_API_KEY=your_key industry-service-assistant
```

### Android
生成签名APK并发布到应用商店

## 技术支持

- 后端API文档：http://localhost:8000/docs
- 项目README：README.md
- 提交Issue反馈问题
