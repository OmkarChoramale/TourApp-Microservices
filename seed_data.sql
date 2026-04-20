USE application_db;
SET FOREIGN_KEY_CHECKS=0;

INSERT INTO notifications (notification_id, user_id, entity_id, subject, message, category, status, created_date) VALUES 
(1, 1, 101, 'Action Needed: Site #101', 'Please approve the new site request', 'ACTION_REQUIRED', 'UNREAD', '2025-01-01 10:00:00')
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO notifications (notification_id, user_id, entity_id, subject, message, category, status, created_date) VALUES 
(2, 1, 550, 'Booking Successful', 'Your booking is confirmed!', 'TRANSACTIONAL', 'UNREAD', '2025-01-02 11:00:00')
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO notifications (notification_id, user_id, entity_id, subject, message, category, status, created_date) VALUES 
(3, 1, 99, 'Audit Alert', 'Safety audit failure logged', 'COMPLIANCE', 'READ', '2025-01-03 12:00:00')
ON DUPLICATE KEY UPDATE status=VALUES(status);

INSERT INTO notifications (notification_id, user_id, entity_id, subject, message, category, status, created_date) VALUES 
(4, 1, 0, 'System Alert', 'System Maintenance at Midnight', 'ANNOUNCEMENT', 'UNREAD', '2025-01-04 12:00:00')
ON DUPLICATE KEY UPDATE status=VALUES(status);


INSERT INTO reports (report_id, scope, metrics, generated_date, generated_by) VALUES
(1, 'SITE', 'Total Sites: 42, Visitors: 1000', '2025-01-01 10:00:00', 1)
ON DUPLICATE KEY UPDATE metrics=VALUES(metrics);

INSERT INTO reports (report_id, scope, metrics, generated_date, generated_by) VALUES
(2, 'EVENT', 'Total Events: 12, Revenue: $5000', '2025-01-02 10:00:00', 1)
ON DUPLICATE KEY UPDATE metrics=VALUES(metrics);

INSERT INTO reports (report_id, scope, metrics, generated_date, generated_by) VALUES
(3, 'PROGRAM', 'Programs Active: 5, Participants: 300', '2025-01-03 10:00:00', 1)
ON DUPLICATE KEY UPDATE metrics=VALUES(metrics);

INSERT INTO reports (report_id, scope, metrics, generated_date, generated_by) VALUES
(4, 'COMPLIANCE', 'Audits Passed: 85%, Failed: 15%', '2025-01-04 10:00:00', 10)
ON DUPLICATE KEY UPDATE metrics=VALUES(metrics);

SET FOREIGN_KEY_CHECKS=1;
