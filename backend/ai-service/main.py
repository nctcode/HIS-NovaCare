import os
import google.generativeai as genai
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
import py_eureka_client.eureka_client as eureka_client
from contextlib import asynccontextmanager

# Cấu hình Gemini
GEMINI_API_KEY = os.getenv("GEMINI_API_KEY", "")
if GEMINI_API_KEY:
    genai.configure(api_key=GEMINI_API_KEY)

# Eureka config
EUREKA_SERVER = os.getenv("EUREKA_CLIENT_SERVICEURL_DEFAULTZONE", "http://localhost:8761/eureka/")
APP_NAME = "ai-service"
APP_PORT = int(os.getenv("PORT", 8000))

@asynccontextmanager
async def lifespan(app: FastAPI):
    # Khởi tạo Eureka client khi app chạy
    try:
        await eureka_client.init_async(
            eureka_server=EUREKA_SERVER,
            app_name=APP_NAME,
            instance_port=APP_PORT,
        )
        print("Successfully registered with Eureka Server.")
    except Exception as e:
        print(f"Failed to register with Eureka: {e}")
    
    yield
    
    # Dừng Eureka client khi app tắt
    try:
        await eureka_client.stop_async()
    except Exception as e:
        print(f"Error stopping Eureka client: {e}")

app = FastAPI(title="NovaCare AI Service", lifespan=lifespan)

class ChatRequest(BaseModel):
    message: str

class ChatResponse(BaseModel):
    reply: str

@app.post("/api/v1/ai/chat", response_model=ChatResponse)
async def chat_with_gemini(request: ChatRequest):
    if not GEMINI_API_KEY:
        # Fallback nếu chưa có API Key
        return ChatResponse(reply=f"[Mock Mode] Bạn vừa hỏi: {request.message}. Vui lòng cung cấp GEMINI_API_KEY để AI hoạt động thật.")
    
    try:
        model = genai.GenerativeModel('gemini-1.5-pro-latest')
        prompt = f"Bạn là một trợ lý y tế thông minh tên là NovaCare AI. Hãy trả lời câu hỏi sau một cách chuyên nghiệp, thân thiện và tuân thủ nguyên tắc y khoa: {request.message}"
        response = model.generate_content(prompt)
        return ChatResponse(reply=response.text)
    except Exception as e:
        print(f"Gemini API Error: {e}")
        raise HTTPException(status_code=500, detail="Có lỗi xảy ra khi giao tiếp với AI Model")

@app.get("/actuator/health")
def health_check():
    return {"status": "UP"}
