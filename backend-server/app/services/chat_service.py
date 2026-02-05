from typing import Dict, List
from datetime import datetime
import logging

logger = logging.getLogger(__name__)

class ChatService:
    def __init__(self):
        self.sessions: Dict[str, List[Dict]] = {}
        self.max_history = 10
    
    def get_session_messages(self, session_id: str) -> List[Dict]:
        if session_id not in self.sessions:
            self.sessions[session_id] = []
        return self.sessions[session_id]
    
    def add_message(self, session_id: str, role: str, content: str):
        if session_id not in self.sessions:
            self.sessions[session_id] = []
        
        self.sessions[session_id].append({
            "role": role,
            "content": content
        })
        
        if len(self.sessions[session_id]) > self.max_history:
            self.sessions[session_id] = self.sessions[session_id][-self.max_history:]
    
    def clear_session(self, session_id: str):
        if session_id in self.sessions:
            self.sessions[session_id] = []
    
    def clear_all_sessions(self):
        self.sessions = {}
    
    def prepare_messages_with_system(
        self,
        session_id: str,
        user_message: str,
        system_prompt: str
    ) -> List[Dict]:
        messages = [{"role": "system", "content": system_prompt}]
        
        session_messages = self.get_session_messages(session_id)
        messages.extend(session_messages)
        
        messages.append({"role": "user", "content": user_message})
        
        return messages
