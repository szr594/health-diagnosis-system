import json
import re


def extract_json_object(text: str) -> dict:
    """Extract one JSON object from plain text or a fenced model response."""
    cleaned = text.strip()
    cleaned = re.sub(r"^```(?:json)?\s*", "", cleaned)
    cleaned = re.sub(r"\s*```$", "", cleaned)
    start, end = cleaned.find("{"), cleaned.rfind("}")
    if start == -1 or end == -1 or end <= start:
        raise ValueError("输出中未找到合法 JSON 对象")
    payload = json.loads(cleaned[start:end + 1])
    if not isinstance(payload, dict):
        raise ValueError("模型输出必须是 JSON 对象")
    return payload
