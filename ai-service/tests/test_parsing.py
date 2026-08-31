import pytest

from app.core.parsing import extract_json_object


def test_extracts_fenced_json_object():
    payload = extract_json_object('```json\n{"risk_level":"low"}\n```')
    assert payload == {"risk_level": "low"}


def test_extracts_object_surrounded_by_model_commentary():
    payload = extract_json_object('分析完成：{"risk_level":"mid"}。')
    assert payload["risk_level"] == "mid"


@pytest.mark.parametrize("value", ["", "no json", "[]"])
def test_rejects_missing_json_object(value):
    with pytest.raises(ValueError):
        extract_json_object(value)
