from pydantic import BaseModel, Field
from typing import Optional

class ChatRequest(BaseModel):
    message: str = Field(..., description="用户输入的消息")
    industry: str = Field(default="general", description="行业模板ID")
    session_id: str = Field(default="", description="会话ID")

class ChatResponse(BaseModel):
    reply: str = Field(..., description="AI回复的内容")
    success: bool = Field(..., description="请求是否成功")
    error: Optional[str] = Field(None, description="错误信息")

class Message(BaseModel):
    role: str
    content: str

class GLMRequest(BaseModel):
    model: str
    messages: list[Message]
    temperature: float = Field(default=0.7, ge=0.0, le=2.0)
    max_tokens: Optional[int] = Field(default=2000)
