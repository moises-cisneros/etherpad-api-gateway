# main.py - CORREGIDO
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel
from typing import Optional
import requests
import os

app = FastAPI(title="Etherpad API Gateway")

# ============ CONFIGURACIÓN ============
def get_api_key():
    try:
        with open("apikey.txt", "r") as f:
            return f.readline().strip()
    except FileNotFoundError:
        print("ERROR: No se encontró el archivo apikey.txt")
        return None

API_KEY = get_api_key()
ETHERDAD_URL = "http://localhost:9001/api/1.3.1"

if not API_KEY:
    print("⚠️  Advertencia: API_KEY no configurada correctamente")

# ============ FUNCIONES DE AYUDA ============
def call_etherpad_api(method: str, **params):
    """Función genérica para llamar a la API de Etherpad"""
    params["apikey"] = API_KEY
    url = f"{ETHERDAD_URL}/{method}"
    
    print(f"DEBUG: Llamando a URL: {url}")  # Para depuración
    print(f"DEBUG: Parámetros: {params}")   # Para depuración
    
    try:
        response = requests.get(url, params=params)
        response.raise_for_status()
        return response.json()
    except requests.exceptions.RequestException as e:
        raise HTTPException(status_code=500, detail=f"Error conectando a Etherpad: {str(e)}")

# ============ MODELOS ============
class PadCreateRequest(BaseModel):
    pad_id: str
    text: Optional[str] = ""

class PadTextUpdate(BaseModel):
    pad_id: str
    text: str

# ============ ENDPOINTS ============
@app.get("/")
async def root():
    return {
        "message": "Etherpad API Gateway",
        "status": "running",
        "api_key_loaded": bool(API_KEY),
        "etherpad_url": ETHERDAD_URL
    }

@app.get("/pads")
async def list_all_pads():
    """Listar todos los pads"""
    result = call_etherpad_api("listAllPads")
    if result.get("code") != 0:
        raise HTTPException(status_code=500, detail=result.get("message"))
    return result.get("data", {}).get("padIDs", [])

@app.post("/pads/create")
async def create_pad(request: PadCreateRequest):
    """Crear un nuevo pad"""
    result = call_etherpad_api("createPad", padID=request.pad_id, text=request.text)
    if result.get("code") == 1:
        return {"message": f"El pad '{request.pad_id}' ya existe"}
    if result.get("code") != 0:
        raise HTTPException(status_code=400, detail=result.get("message"))
    return {"message": f"Pad '{request.pad_id}' creado exitosamente"}

@app.get("/pads/{pad_id}/content")
async def get_pad_content(pad_id: str):
    """Obtener contenido de un pad"""
    result = call_etherpad_api("getText", padID=pad_id)
    if result.get("code") != 0:
        raise HTTPException(status_code=404, detail=f"Pad '{pad_id}' no encontrado")
    return {
        "pad_id": pad_id,
        "content": result.get("data", {}).get("text", "")
    }

@app.post("/pads/{pad_id}/content")
async def set_pad_content(pad_id: str, update: PadTextUpdate):
    """Actualizar contenido de un pad"""
    if pad_id != update.pad_id:
        raise HTTPException(status_code=400, detail="IDs no coinciden")
    
    # Nota: setText requiere POST, no GET
    params = {
        "apikey": API_KEY,
        "padID": pad_id,
        "text": update.text
    }
    url = f"{ETHERDAD_URL}/setText"
    
    try:
        # Usar POST en lugar de GET para setText
        response = requests.post(url, data=params)
        response.raise_for_status()
        result = response.json()
        
        if result.get("code") != 0:
            raise HTTPException(status_code=500, detail=result.get("message"))
        return {"message": f"Pad '{pad_id}' actualizado"}
    except requests.exceptions.RequestException as e:
        raise HTTPException(status_code=500, detail=f"Error conectando a Etherpad: {str(e)}")

@app.delete("/pads/{pad_id}")
async def delete_pad(pad_id: str):
    """Eliminar un pad"""
    result = call_etherpad_api("deletePad", padID=pad_id)
    if result.get("code") != 0:
        raise HTTPException(status_code=404, detail=f"Pad '{pad_id}' no encontrado")
    return {"message": f"Pad '{pad_id}' eliminado"}

if __name__ == "__main__":
    import uvicorn
    uvicorn.run(app, host="0.0.0.0", port=8000)