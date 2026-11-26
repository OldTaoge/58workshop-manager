import unittest
from datetime import datetime

from door_sync_service import normalize_open_event


class DoorEventNormalizationTests(unittest.TestCase):
    def setUp(self):
        self.target = {"accessControlId": 1, "accessCode": "1"}
        self.fallback = datetime.now().astimezone()

    def test_serial_number_is_used_as_device_key(self):
        event = {
            "serialNo": 7,
            "employeeNo": "42",
            "name": "Test User",
            "doorNo": 1,
            "time": "2026-09-30T10:00:00+08:00",
            "type": "openDoor",
        }
        normalized = normalize_open_event(event, self.target, self.fallback)
        self.assertIsNotNone(normalized)
        self.assertEqual("serial:7", normalized["deviceEventKey"])
        self.assertEqual("success", normalized["result"])
        self.assertEqual("openDoor", normalized["eventType"])

    def test_missing_serial_number_produces_stable_key(self):
        event = {
            "employeeNo": "42",
            "doorNo": "1",
            "time": "2026-09-30T10:00:00+08:00",
            "major": 5,
            "minor": 75,
        }
        first = normalize_open_event(event, self.target, self.fallback)
        second = normalize_open_event(event, self.target, self.fallback)
        self.assertIsNotNone(first)
        self.assertEqual(first["deviceEventKey"], second["deviceEventKey"])
        self.assertTrue(first["deviceEventKey"].startswith("sha256:"))

    def test_event_without_user_is_ignored(self):
        event = {
            "serialNo": 8,
            "time": "2026-09-30T10:00:00+08:00",
            "type": "doorStatus",
        }
        self.assertIsNone(normalize_open_event(event, self.target, self.fallback))


if __name__ == "__main__":
    unittest.main()
