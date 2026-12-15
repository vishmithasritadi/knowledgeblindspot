CREATE TABLE assessments (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    title VARCHAR(160) NOT NULL,
    instructions TEXT,
    status VARCHAR(16) NOT NULL DEFAULT 'ACTIVE',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_assessments_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE assessment_questions (
    assessment_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    position INT NOT NULL,
    PRIMARY KEY (assessment_id, question_id),
    CONSTRAINT fk_assessment_questions_assessment FOREIGN KEY (assessment_id) REFERENCES assessments(id),
    CONSTRAINT fk_assessment_questions_question FOREIGN KEY (question_id) REFERENCES questions(id)
);

CREATE TABLE attempts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learner_id BIGINT NOT NULL,
    assessment_id BIGINT NOT NULL,
    started_at TIMESTAMP NOT NULL,
    submitted_at TIMESTAMP,
    score DECIMAL(5,2),
    correct_count INT,
    total_count INT,
    status VARCHAR(16) NOT NULL DEFAULT 'IN_PROGRESS',
    CONSTRAINT fk_attempts_learner FOREIGN KEY (learner_id) REFERENCES users(id),
    CONSTRAINT fk_attempts_assessment FOREIGN KEY (assessment_id) REFERENCES assessments(id)
);

CREATE TABLE learner_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attempt_id BIGINT NOT NULL,
    learner_id BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    selected_option_id BIGINT,
    correct BOOLEAN NOT NULL,
    confidence INT NOT NULL,
    answered_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_answers_attempt FOREIGN KEY (attempt_id) REFERENCES attempts(id),
    CONSTRAINT fk_answers_learner FOREIGN KEY (learner_id) REFERENCES users(id),
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_answers_option FOREIGN KEY (selected_option_id) REFERENCES question_options(id),
    CONSTRAINT ck_answer_confidence CHECK (confidence BETWEEN 1 AND 5)
);

CREATE TABLE diagnostic_evidence (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learner_id BIGINT NOT NULL,
    concept_id BIGINT NOT NULL,
    evidence_type VARCHAR(32) NOT NULL,
    evidence_value DECIMAL(6,4) NOT NULL,
    observations INT NOT NULL DEFAULT 1,
    evidence_text TEXT NOT NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_evidence_learner FOREIGN KEY (learner_id) REFERENCES users(id),
    CONSTRAINT fk_evidence_concept FOREIGN KEY (concept_id) REFERENCES concepts(id)
);

CREATE TABLE blindspot_diagnoses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learner_id BIGINT NOT NULL,
    concept_id BIGINT NOT NULL,
    score DECIMAL(6,4) NOT NULL,
    status VARCHAR(16) NOT NULL,
    limitations TEXT,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_diagnosis_learner FOREIGN KEY (learner_id) REFERENCES users(id),
    CONSTRAINT fk_diagnosis_concept FOREIGN KEY (concept_id) REFERENCES concepts(id)
);

CREATE TABLE learner_profiles (
    learner_id BIGINT PRIMARY KEY,
    last_assessment_at TIMESTAMP,
    assessments_completed INT NOT NULL DEFAULT 0,
    average_score DECIMAL(5,2),
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_profile_learner FOREIGN KEY (learner_id) REFERENCES users(id)
);

CREATE TABLE interventions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    learner_id BIGINT NOT NULL,
    concept_id BIGINT,
    type VARCHAR(32) NOT NULL,
    title VARCHAR(160) NOT NULL,
    description TEXT NOT NULL,
    status VARCHAR(16) NOT NULL DEFAULT 'OPEN',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_intervention_learner FOREIGN KEY (learner_id) REFERENCES users(id),
    CONSTRAINT fk_intervention_concept FOREIGN KEY (concept_id) REFERENCES concepts(id)
);

INSERT INTO assessments (subject_id, title, instructions)
SELECT id, 'Java Foundations Check', 'Answer each question, then choose your confidence before submitting.'
FROM subjects WHERE name = 'Java Programming';

INSERT INTO questions (subject_id, prompt, question_type, difficulty, explanation)
SELECT s.id, q.prompt, q.question_type, q.difficulty, q.explanation
FROM subjects s JOIN (
    SELECT 'Java Programming' subject_name, 'Which declaration is suitable for a whole number counter?' prompt, 'MULTIPLE_CHOICE' question_type, 'EASY' difficulty, 'int is an appropriate primitive type for a typical whole-number counter.' explanation
    UNION ALL SELECT 'Java Programming', 'A loop must execute a known number of times. Which construct is usually clearest?', 'MULTIPLE_CHOICE', 'EASY', 'A for loop expresses a known iteration count directly.'
    UNION ALL SELECT 'Java Programming', 'Which collection preserves unique keys and provides key-based lookup?', 'MULTIPLE_CHOICE', 'MEDIUM', 'A Map associates unique keys with values.'
    UNION ALL SELECT 'Java Programming', 'You add 5 to an int variable and later need to store a decimal result. What issue should you expect?', 'SCENARIO', 'MEDIUM', 'Integer arithmetic may truncate or lose precision before conversion.'
) q ON q.subject_name = s.name;

INSERT INTO question_options (question_id, text, correct)
SELECT q.id, o.text, o.correct FROM questions q JOIN (
    SELECT 'Which declaration is suitable for a whole number counter?' prompt, 'int count = 0;' text, TRUE correct
    UNION ALL SELECT 'Which declaration is suitable for a whole number counter?', 'String count = 0;', FALSE
    UNION ALL SELECT 'Which declaration is suitable for a whole number counter?', 'double count = true;', FALSE
    UNION ALL SELECT 'A loop must execute a known number of times. Which construct is usually clearest?', 'for loop', TRUE
    UNION ALL SELECT 'A loop must execute a known number of times. Which construct is usually clearest?', 'while loop with no condition', FALSE
    UNION ALL SELECT 'A loop must execute a known number of times. Which construct is usually clearest?', 'goto loop', FALSE
    UNION ALL SELECT 'Which collection preserves unique keys and provides key-based lookup?', 'Map', TRUE
    UNION ALL SELECT 'Which collection preserves unique keys and provides key-based lookup?', 'Queue', FALSE
    UNION ALL SELECT 'Which collection preserves unique keys and provides key-based lookup?', 'List with duplicate keys', FALSE
    UNION ALL SELECT 'You add 5 to an int variable and later need to store a decimal result. What issue should you expect?', 'Integer arithmetic may lose fractional precision', TRUE
    UNION ALL SELECT 'You add 5 to an int variable and later need to store a decimal result. What issue should you expect?', 'All variables become Strings', FALSE
    UNION ALL SELECT 'You add 5 to an int variable and later need to store a decimal result. What issue should you expect?', 'The compiler always converts to long', FALSE
) o ON o.prompt = q.prompt;

INSERT INTO question_concepts (question_id, concept_id)
SELECT q.id, c.id FROM questions q JOIN concepts c ON c.name =
CASE WHEN q.prompt LIKE '%declaration%' THEN 'Variables and Types'
     WHEN q.prompt LIKE '%loop%' THEN 'Control Flow'
     WHEN q.prompt LIKE '%collection%' THEN 'Collections'
     ELSE 'Variables and Types' END;

INSERT INTO assessment_questions (assessment_id, question_id, position)
SELECT a.id, q.id, ROW_NUMBER() OVER (ORDER BY q.id)
FROM assessments a JOIN questions q ON q.subject_id = a.subject_id;
