import unittest
from unittest.mock import Mock

from door_sync_service import BackendClient, ServiceConfig, DoorSyncWorker, HealthState, HikvisionDoorClient


class DirectorySyncRevisionTests(unittest.TestCase):
    def config(self):
        return ServiceConfig("http://mock.invalid/api", "test-only", "test", "test")

    def test_result_echoes_exact_task_revision(self):
        backend = BackendClient(self.config())
        backend.session = Mock()
        backend.session.post.return_value.json.return_value = {"success": True}
        backend.report_result(7, True, sync_revision=19)
        self.assertEqual(
            {"syncRecordId": 7, "success": True, "syncRevision": 19},
            backend.session.post.call_args.kwargs["json"],
        )

    def test_worker_reports_revision_on_success(self):
        worker = DoorSyncWorker(self.config(), mock=False, state=HealthState())
        worker.backend = Mock()
        worker.client_for = Mock(return_value=Mock())
        worker.process([{"ipAddress": "mock.invalid", "users": [
            {"syncRecordId": 7, "syncRevision": 19, "operation": "DELETE"}
        ]}], report=True)
        worker.backend.report_result.assert_called_once_with(7, True, sync_revision=19)

    def test_worker_reports_revision_on_failure(self):
        worker = DoorSyncWorker(self.config(), mock=False, state=HealthState())
        worker.backend = Mock()
        device = Mock()
        device.delete_user.side_effect = RuntimeError("test-only failure")
        worker.client_for = Mock(return_value=device)
        with self.assertLogs("door-sync", level="ERROR"):
            worker.process([{"ipAddress": "mock.invalid", "users": [
                {"syncRecordId": 7, "syncRevision": 19, "operation": "DELETE"}
            ]}], report=True)
        worker.backend.report_result.assert_called_once_with(7, False, "test-only failure", sync_revision=19)

    def test_device_payload_preserves_bounded_authorization_instead_of_default_long_term_window(self):
        config = self.config()
        config.allow_writes = True
        config.verify_tls = True
        client = HikvisionDoorClient("mock.invalid", config)
        client.search_users_by_employee_no = Mock(return_value={"UserInfoSearch": {"UserInfo": []}})
        client._request_json = Mock(return_value={"statusCode": 1})
        window = {"enable": True, "beginTime": "2026-10-26T14:00:00", "endTime": "2026-10-26T16:00:00", "timeType": "local"}
        client.upsert_user({"employeeNo": "42", "fullName": "Synthetic", "valid": window})
        payload = client._request_json.call_args.args[2]
        self.assertEqual(window, payload["UserInfo"]["Valid"])
        self.assertEqual("42", payload["UserInfo"]["employeeNo"])


if __name__ == "__main__":
    unittest.main()
