from fastapi import FastAPI, HTTPException
from fastapi.middleware.cors import CORSMiddleware
from contextlib import asynccontextmanager
import logging
import os
from dotenv import load_dotenv
from app.config_manager import Config
from app.services.llm_service import LLMService
from app.services.chat_service import ChatService
from app.models.models import ChatRequest, ChatResponse

load_dotenv()

logging.basicConfig(
    level=logging.INFO,
    format='%(asctime)s - %(name)s - %(levelname)s - %(message)s'
)
logger = logging.getLogger(__name__)

from typing import Optional

llm_service: Optional[LLMService] = None
chat_service: Optional[ChatService] = None
config: Optional[Config] = None

@asynccontextmanager
async def lifespan(app: FastAPI):
    global llm_service, chat_service, config
    
    logger.info("Initializing services...")
    
    config = Config()
    
    glm_url = os.getenv('GLM_API_KEY') or config.get_glm_api_key()
    glm_api_key = os.getenv('GLM_API_KEY') or config.get_glm_api_key()
    glm_model = config.get_glm_model()
    
    if not glm_api_key:
        logger.warning("GLM API key not configured. Using dummy mode.")
    else:
        llm_service = LLMService(
            url=config.get_glm_url(),
            api_key=glm_api_key,
            model=glm_model
        )
        logger.info("LLM service initialized")
    
    chat_service = ChatService()
    logger.info("Chat service initialized")
    
    yield
    
    logger.info("Shutting down services...")

app = FastAPI(
    title="行业服务助手 API",
    description="智能咨询助手后端服务",
    version="1.0.0",
    lifespan=lifespan
)

app.add_middleware(
    CORSMiddleware,
    allow_origins=["*"],
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)

@app.get("/")
async def root():
    return {
        "message": "行业服务助手 API",
        "version": "1.0.0",
        "status": "running"
    }

@app.get("/health")
async def health_check():
    return {"status": "healthy"}

@app.post("/chat", response_model=ChatResponse)
async def chat(request: ChatRequest):
    try:
        assert config is not None
        assert chat_service is not None
        
        template = config.get_industry_template(request.industry)
        
        if not template:
            template = config.get_industry_template("general")
        
        assert template is not None
        system_prompt = template.get("system_prompt", "你是一个智能助手。")
        
        chat_service.add_message(request.session_id, "user", request.message)
        
        messages = chat_service.prepare_messages_with_system(
            request.session_id,
            request.message,
            system_prompt
        )
        
        if not llm_service:
            reply = "【演示模式】这是一个模拟的AI回复。请配置真实的GLM API Key来启用AI功能。"
        else:
            reply = await llm_service.chat(messages)
            
            if not reply:
                logger.error("Failed to get response from LLM")
                reply = "抱歉，AI服务暂时不可用，请稍后再试。"
            else:
                chat_service.add_message(request.session_id, "assistant", reply)
        
        return ChatResponse(
            reply=reply,
            success=True
        )
        
    except Exception as e:
        logger.error(f"Error in chat endpoint: {e}", exc_info=True)
        return ChatResponse(
            reply="",
            success=False,
            error=str(e)
        )

@app.get("/templates")
async def get_templates():
    assert config is not None
    templates = config.get_all_industry_templates()
    return {
        "templates": [
            {
                "id": key,
                "name": value.get("name", ""),
                "prompt": value.get("system_prompt", "")
            }
            for key, value in templates.items()
        ]
    }

if __name__ == "__main__":
    import uvicorn
    
    # 在命令行运行时，直接读取配置
    temp_config = Config()
    host = os.getenv('SERVER_HOST') or temp_config.get_server_host()
    port = int(os.getenv('SERVER_PORT') or temp_config.get_server_port())
    
    uvicorn.run(
        "app.main:app",
        host=host,
        port=port,
        reload=True
    )
