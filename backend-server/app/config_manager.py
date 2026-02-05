import yaml
from typing import Dict, Any, Optional
from pathlib import Path

class Config:
    def __init__(self, config_path: str = "app/config.yaml"):
        self.config_path = Path(config_path)
        self.config: Dict[str, Any] = {}
        self.load_config()
    
    def load_config(self):
        if self.config_path.exists():
            with open(self.config_path, 'r', encoding='utf-8') as f:
                self.config = yaml.safe_load(f)
        else:
            raise FileNotFoundError(f"Config file not found: {self.config_path}")
    
    def get_glm_config(self) -> Dict[str, str]:
        return self.config.get('glm', {})
    
    def get_glm_url(self) -> str:
        return self.get_glm_config().get('url', '')
    
    def get_glm_api_key(self) -> str:
        return self.get_glm_config().get('api_key', '')
    
    def get_glm_model(self) -> str:
        return self.get_glm_config().get('model', 'glm-4')
    
    def get_server_config(self) -> Dict[str, Any]:
        return self.config.get('server', {})
    
    def get_server_host(self) -> str:
        return self.get_server_config().get('host', '0.0.0.0')
    
    def get_server_port(self) -> int:
        return self.get_server_config().get('port', 8000)
    
    def get_industry_template(self, industry_id: str) -> Optional[Dict[str, str]]:
        templates = self.config.get('industry_templates', {})
        return templates.get(industry_id)
    
    def get_all_industry_templates(self) -> Dict[str, Dict[str, str]]:
        return self.config.get('industry_templates', {})
