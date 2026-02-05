# 行业服务助手 - Backend Server

基于FastAPI的智能咨询助手后端服务。

## 快速启动

### 安装依赖
```bash
pip install -r requirements.txt
```

### 配置
```bash
cp .env.example .env
# 编辑.env文件，配置GLM API Key
```

### 运行
```bash
uvicorn app.main:app --host 0.0.0.0 --port 8000 --reload
```

或直接运行：
```bash
python -m app.main
```

## API文档

启动后访问 http://localhost:8000/docs 查看完整API文档。

## 主要接口

- `POST /chat` - 发送消息获取AI回复
- `GET /templates` - 获取行业模板列表
- `GET /health` - 健康检查
