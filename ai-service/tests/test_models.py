import pytest
from pydantic import ValidationError

from app.models.diagnosis import DiagnosisRequest, DiagnosisResult


def test_diagnosis_request_accepts_valid_boundary_values():
    request = DiagnosisRequest(
        symptom_description="头痛两天",
        age=130,
        gender="unknown",
    )
    assert request.age == 130


def test_diagnosis_request_rejects_invalid_gender():
    with pytest.raises(ValidationError):
        DiagnosisRequest(symptom_description="头痛两天", gender="other")


def test_diagnosis_result_rejects_unknown_risk_level():
    with pytest.raises(ValidationError):
        DiagnosisResult(
            risk_level="critical",
            possible_diseases=["待排查"],
            suggested_department="全科医学科",
            advice="请线下就医",
            disclaimer="仅供参考",
        )


def test_diagnosis_result_limits_possible_diseases():
    with pytest.raises(ValidationError):
        DiagnosisResult(
            risk_level="low",
            possible_diseases=["a", "b", "c", "d", "e"],
            suggested_department="全科医学科",
            advice="请观察症状",
            disclaimer="仅供参考",
        )
