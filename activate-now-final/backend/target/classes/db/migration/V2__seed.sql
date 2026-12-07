-- Placeholder seed data. Align names/amounts with the Figma design if they differ.
INSERT INTO schools (id, name, logo_url)
VALUES (1, 'Greenfield International School', NULL);

INSERT INTO students (id, full_name, grade, avatar_url, school_id)
VALUES (1, 'Aarav Sharma', 'Grade 8 - B', NULL, 1);

INSERT INTO fee_summaries (student_id, total_amount, paid_amount, due_amount, due_date, currency)
VALUES (1, 60000.00, 45000.00, 15000.00, '2026-12-31', 'INR');
