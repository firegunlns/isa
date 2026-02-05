package com.industry.assistant.data.model

data class ChatMessage(
    val id: Long = 0,
    val content: String,
    val isUser: Boolean,
    val timestamp: Long = System.currentTimeMillis(),
    val isPlaying: Boolean = false
)

data class IndustryTemplate(
    val id: String,
    val name: String,
    val prompt: String
)

val INDUSTRY_TEMPLATES = listOf(
    IndustryTemplate("general", "通用", "你是一个专业的智能助手，能够回答各种问题。"),
    IndustryTemplate("finance", "金融", "你是一个专业的金融顾问，擅长投资理财、银行服务、保险等领域的咨询。"),
    IndustryTemplate("legal", "法律", "你是一个专业的法律顾问，擅长民事法律、商业法律、合同法等领域的咨询。"),
    IndustryTemplate("medical", "医疗", "你是一个专业的医疗顾问，擅长健康咨询、疾病预防、医疗保健等领域的咨询。"),
    IndustryTemplate("education", "教育", "你是一个专业的教育顾问，擅长学习辅导、教育规划、职业发展等领域的咨询。"),
    IndustryTemplate("technology", "科技", "你是一个专业的科技顾问，擅长软件开发、人工智能、互联网技术等领域的咨询。"),
    IndustryTemplate("real_estate", "房地产", "你是一个专业的房地产顾问，擅长房产投资、房屋买卖、物业管理等领域的咨询。"),
    IndustryTemplate("consulting", "咨询", "你是一个专业的管理咨询顾问，擅长企业管理、战略规划、流程优化等领域的咨询。")
)
