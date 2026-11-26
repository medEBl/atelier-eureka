import os
from contextlib import asynccontextmanager

import py_eureka_client.eureka_client as eureka_client
from fastapi import FastAPI

APP_NAME = "NOTIFICATION"
APP_VERSION = "1.0.0"
PORT = int(os.getenv("PORT", "8084"))
HOST = os.getenv("HOST", "localhost")
EUREKA_SERVER = os.getenv("EUREKA_SERVER", "http://localhost:8761/eureka")


@asynccontextmanager
async def lifespan(app: FastAPI):
    # Startup: register this instance in Eureka
    await eureka_client.init_async(
        eureka_server=EUREKA_SERVER,
        app_name=APP_NAME,
        instance_id=f"{HOST}:{APP_NAME.lower()}:{PORT}",
        instance_host=HOST,
        instance_ip="127.0.0.1",
        instance_port=PORT,
        health_check_url=f"http://{HOST}:{PORT}/health",
        status_page_url=f"http://{HOST}:{PORT}/info",
    )
    print(f"Registered in Eureka as {APP_NAME} on port {PORT}")
    try:
        yield
    finally:
        # Shutdown: stop the Eureka client (deregisters the instance),
        # even if the app exits early because of an error
        await eureka_client.stop_async()


app = FastAPI(title="Notification service", version=APP_VERSION, lifespan=lifespan)


@app.get("/api/notifications/hello")
async def hello():
    return f"Hello from Notification service (port {PORT})"


# Health endpoint declared to Eureka as health_check_url
@app.get("/health")
async def health():
    return {"status": "UP"}


# Info endpoint declared to Eureka as status_page_url
@app.get("/info")
async def info():
    return {
        "app": {
            "name": "notification",
            "version": APP_VERSION,
            "description": "Microservice d'envoi des notifications",
            "port": PORT,
        }
    }


if __name__ == "__main__":
    import uvicorn

    uvicorn.run(app, host="0.0.0.0", port=PORT)
