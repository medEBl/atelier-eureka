import os
from contextlib import asynccontextmanager

import py_eureka_client.eureka_client as eureka_client
from fastapi import FastAPI

APP_NAME = "NOTIFICATION"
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
        status_page_url=f"http://{HOST}:{PORT}/docs",
    )
    print(f"Registered in Eureka as {APP_NAME} on port {PORT}")
    try:
        yield
    finally:
        # Shutdown: stop the Eureka client (deregisters the instance),
        # even if the app exits early because of an error
        await eureka_client.stop_async()


app = FastAPI(title="Notification service", lifespan=lifespan)


@app.get("/api/notifications/hello")
async def hello():
    return f"Hello from Notification service (port {PORT})"


if __name__ == "__main__":
    import uvicorn

    uvicorn.run(app, host="0.0.0.0", port=PORT)
