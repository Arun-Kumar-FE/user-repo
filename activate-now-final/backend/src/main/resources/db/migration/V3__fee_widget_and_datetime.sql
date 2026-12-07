-- Fee widget in the design shows an annual fee and an interest rate.
ALTER TABLE fee_summaries
    ADD COLUMN annual_fee    DECIMAL(12, 2) NOT NULL DEFAULT 0.00,
    ADD COLUMN interest_rate DECIMAL(5, 2)  NOT NULL DEFAULT 0.00;

UPDATE fee_summaries SET annual_fee = 340000.00, interest_rate = 0.00 WHERE student_id = 1;

-- Match the Figma sample student.
UPDATE students SET full_name = 'Jessica John Jones', grade = 'FS1 Acacia' WHERE id = 1;

-- Hibernate maps java.time.Instant to DATETIME(6) on MySQL; `ddl-auto: validate` rejects TIMESTAMP.
ALTER TABLE activations MODIFY created_at DATETIME(6) NOT NULL DEFAULT CURRENT_TIMESTAMP(6);
