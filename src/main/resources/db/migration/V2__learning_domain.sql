CREATE TABLE subjects (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL UNIQUE,
    description TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE concepts (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    name VARCHAR(160) NOT NULL,
    description TEXT,
    difficulty VARCHAR(16) NOT NULL DEFAULT 'MEDIUM',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_concepts_subject FOREIGN KEY (subject_id) REFERENCES subjects(id),
    CONSTRAINT uk_concept_subject_name UNIQUE (subject_id, name)
);

CREATE TABLE concept_dependencies (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    concept_id BIGINT NOT NULL,
    prerequisite_id BIGINT NOT NULL,
    required_strength VARCHAR(16) NOT NULL DEFAULT 'REQUIRED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_dependency_concept FOREIGN KEY (concept_id) REFERENCES concepts(id),
    CONSTRAINT fk_dependency_prerequisite FOREIGN KEY (prerequisite_id) REFERENCES concepts(id),
    CONSTRAINT uk_concept_dependency UNIQUE (concept_id, prerequisite_id),
    CONSTRAINT ck_dependency_not_self CHECK (concept_id <> prerequisite_id)
);

CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    subject_id BIGINT NOT NULL,
    prompt TEXT NOT NULL,
    question_type VARCHAR(32) NOT NULL,
    difficulty VARCHAR(16) NOT NULL,
    explanation TEXT,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_questions_subject FOREIGN KEY (subject_id) REFERENCES subjects(id)
);

CREATE TABLE question_options (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    question_id BIGINT NOT NULL,
    text TEXT NOT NULL,
    correct BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_options_question FOREIGN KEY (question_id) REFERENCES questions(id)
);

CREATE TABLE question_concepts (
    question_id BIGINT NOT NULL,
    concept_id BIGINT NOT NULL,
    PRIMARY KEY (question_id, concept_id),
    CONSTRAINT fk_question_concepts_question FOREIGN KEY (question_id) REFERENCES questions(id),
    CONSTRAINT fk_question_concepts_concept FOREIGN KEY (concept_id) REFERENCES concepts(id)
);

INSERT INTO subjects (name, description) VALUES
('Java Programming', 'Core Java syntax, types, control flow, collections and JVM fundamentals'),
('Object-Oriented Programming', 'Classes, interfaces, inheritance, polymorphism and encapsulation'),
('Data Structures', 'Arrays, lists, stacks, queues, trees and complexity'),
('Database Management Systems', 'Relational modelling, SQL, transactions and normalization');

INSERT INTO concepts (subject_id, name, description, difficulty)
SELECT s.id, c.name, c.description, c.difficulty
FROM subjects s
JOIN (
    SELECT 'Java Programming' subject_name, 'Variables and Types' name, 'Primitive and reference data types' description, 'EASY' difficulty
    UNION ALL SELECT 'Java Programming', 'Control Flow', 'Conditions and loops', 'EASY'
    UNION ALL SELECT 'Java Programming', 'Collections', 'Lists, maps and sets', 'MEDIUM'
    UNION ALL SELECT 'Object-Oriented Programming', 'Classes and Objects', 'Class design and object instantiation', 'EASY'
    UNION ALL SELECT 'Object-Oriented Programming', 'Inheritance', 'Type hierarchies and reuse', 'MEDIUM'
    UNION ALL SELECT 'Object-Oriented Programming', 'Polymorphism', 'Dynamic dispatch and abstraction', 'MEDIUM'
    UNION ALL SELECT 'Data Structures', 'Arrays', 'Indexed contiguous storage', 'EASY'
    UNION ALL SELECT 'Data Structures', 'Linked Lists', 'Node-based linear storage', 'MEDIUM'
    UNION ALL SELECT 'Data Structures', 'Trees', 'Hierarchical data structures', 'MEDIUM'
    UNION ALL SELECT 'Database Management Systems', 'SQL Basics', 'Queries and filters', 'EASY'
    UNION ALL SELECT 'Database Management Systems', 'Relational Modeling', 'Entities, keys and relationships', 'MEDIUM'
    UNION ALL SELECT 'Database Management Systems', 'Normalization', 'Reducing relational redundancy', 'HARD'
) c ON c.subject_name = s.name;
