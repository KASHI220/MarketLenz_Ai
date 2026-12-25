import io, os, uuid
from typing import List, Optional
from fastapi import FastAPI, HTTPException
from pydantic import BaseModel, Field
import matplotlib
matplotlib.use("Agg")
import matplotlib.pyplot as plt
import boto3

app = FastAPI(title="MarketLenz Analytics Service", version="1.0.0")
class ChartRequest(BaseModel):
    title: str = Field(min_length=1, max_length=150)
    labels: List[str] = Field(min_length=1)
    values: List[float] = Field(min_length=1)
    chartType: str = "bar"
    workspaceId: Optional[str] = None
    chatId: Optional[str] = None

@app.get("/health")
def health(): return {"status": "UP"}

@app.post("/api/charts")
def create_chart(req: ChartRequest):
    if len(req.labels) != len(req.values): raise HTTPException(400, "labels and values must have the same length")
    if req.chartType not in ("bar", "line", "pie"): raise HTTPException(400, "chartType must be bar, line, or pie")
    fig, ax = plt.subplots(figsize=(10, 5))
    if req.chartType == "bar": ax.bar(req.labels, req.values)
    elif req.chartType == "line": ax.plot(req.labels, req.values, marker="o")
    else: ax.pie(req.values, labels=req.labels, autopct="%1.1f%%")
    ax.set_title(req.title)
    if req.chartType != "pie":
        ax.set_ylabel("Value")
        ax.tick_params(axis="x", rotation=25)
    fig.tight_layout()
    output = io.BytesIO(); fig.savefig(output, format="png", dpi=160); plt.close(fig); output.seek(0)
    object_key = f"charts/{req.workspaceId or 'general'}/{uuid.uuid4()}.png"
    endpoint = os.getenv("MINIO_ENDPOINT", "http://localhost:9000")
    s3 = boto3.client("s3", endpoint_url=endpoint, aws_access_key_id=os.getenv("MINIO_ROOT_USER", "marketlenz"), aws_secret_access_key=os.getenv("MINIO_ROOT_PASSWORD", "change_me_minio"), region_name="us-east-1")
    bucket = os.getenv("MINIO_BUCKET", "marketlenz-documents")
    try:
        s3.head_bucket(Bucket=bucket)
    except Exception:
        s3.create_bucket(Bucket=bucket)
    s3.put_object(Bucket=bucket, Key=object_key, Body=output.getvalue(), ContentType="image/png")
    return {"objectKey": object_key, "bucket": bucket, "contentType": "image/png", "chatId": req.chatId}
