CREATE TABLE schools (
    id       BIGINT       NOT NULL AUTO_INCREMENT,
    name     VARCHAR(150) NOT NULL,
    logo_url VARCHAR(500),
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE students (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    full_name  VARCHAR(100) NOT NULL,
    grade      VARCHAR(50),
    avatar_url VARCHAR(500),
    school_id  BIGINT       NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT fk_students_school FOREIGN KEY (school_id) REFERENCES schools (id)
) ENGINE = InnoDB;

CREATE TABLE fee_summaries (
    id           BIGINT        NOT NULL AUTO_INCREMENT,
    student_id   BIGINT        NOT NULL,
    total_amount DECIMAL(12, 2) NOT NULL,
    paid_amount  DECIMAL(12, 2) NOT NULL,
    due_amount   DECIMAL(12, 2) NOT NULL,
    due_date     DATE,
    currency     CHAR(3)       NOT NULL DEFAULT 'INR',
    PRIMARY KEY (id),
    CONSTRAINT uq_fee_student UNIQUE (student_id),
    CONSTRAINT fk_fee_student FOREIGN KEY (student_id) REFERENCES students (id)
) ENGINE = InnoDB;

CREATE TABLE activations (
    id         BIGINT       NOT NULL AUTO_INCREMENT,
    student_id BIGINT       NOT NULL,
    full_name  VARCHAR(100) NOT NULL,
    phone      VARCHAR(13)  NOT NULL,
    email      VARCHAR(254) NOT NULL,
    pan        CHAR(10)     NOT NULL,
    status     VARCHAR(20)  NOT NULL,
    created_at TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP,
    PRIMARY KEY (id),
    CONSTRAINT uq_activation_student UNIQUE (student_id),
    CONSTRAINT fk_activation_student FOREIGN KEY (student_id) REFERENCES students (id)
) ENGINE = InnoDB;
