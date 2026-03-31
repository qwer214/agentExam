import base64
import io

from flask import Flask, request, jsonify
import requests
from PIL import Image

"""
一个独立的示例后端服务：

功能：
- 接收前端传来的 base64 摄像头截图
- 调用本机 Ollama HTTP API，让模型判断“电脑前是否有人”
- 返回 result: "Yes" 或 "No"

运行方式：
1. 保证 Ollama 已启动：
   ollama serve

2. 安装依赖：
   pip install flask requests pillow

3. 启动本服务：
   python ollama_face_verify.py

4. 前端会调用：http://localhost:8000/face-verify
"""

app = Flask(__name__)

OLLAMA_URL = "http://localhost:11434/api/generate"
MODEL_NAME = "deepseek-coder"  # TODO: 替换为你用于视觉/多模态的模型名


def extract_base64_data(data_url: str) -> bytes:
  """
  从 data:image/jpeg;base64,... 中截取纯 base64，并解码为字节
  """
  if "," in data_url:
    _, b64data = data_url.split(",", 1)
  else:
    b64data = data_url
  return base64.b64decode(b64data)


def build_prompt() -> str:
  """
  构造提示词：告诉模型你只需要回答 Yes/No。
  这里利用 Ollama 文档中的 /api/generate 使用方式：[Ollama API 交互](https://www.runoob.com/ollama/ollama-api.html)
  """
  return (
    "你将看到一张来自考试电脑摄像头的图片。"
    "请严格判断：电脑屏幕前是否有一个人正坐在电脑前。"
    "如果是，请只回答：Yes\n"
    "如果不是，请只回答：No\n"
    "不要输出其他任何内容。"
  )


@app.post("/face-verify")
def face_verify():
  data = request.get_json(silent=True) or {}
  image_data_url = data.get("image")

  if not image_data_url:
    return jsonify({"error": "missing image"}), 400

  try:
    # 如果你要在后续做图像预处理，可先用 Pillow 打开
    img_bytes = extract_base64_data(image_data_url)
    _ = Image.open(io.BytesIO(img_bytes))  # 占位，当前不做额外处理
  except Exception as e:
    return jsonify({"error": f"invalid image: {e}"}), 400

  # 调用本地 Ollama 模型
  try:
    payload = {
      "model": MODEL_NAME,
      "prompt": build_prompt(),
      "stream": False
    }
    # 这里直接用文本 prompt；如果你后面换成多模态模型，
    # 可以扩展 payload 结构，把图片一起传给模型（取决于具体模型支持方式）。
    resp = requests.post(OLLAMA_URL, json=payload, timeout=60)
    resp.raise_for_status()
    data = resp.json()
    text = (data.get("response") or "").strip()
  except Exception as e:
    return jsonify({"error": f"ollama request failed: {e}"}), 500

  # 解析模型输出，只抽取 Yes/No
  normalized = text.lower()
  if "yes" in normalized and "no" not in normalized:
    result = "Yes"
  elif "no" in normalized and "yes" not in normalized:
    result = "No"
  else:
    # 输出不规范时，保守处理为 No
    result = "No"

  return jsonify({
    "result": result,
    "raw": text
  })


if __name__ == "__main__":
  app.run(host="0.0.0.0", port=8000, debug=True)

