-- =========================================
-- TABLE: books
-- =========================================

CREATE TABLE books (
                       id SERIAL PRIMARY KEY,
                       title VARCHAR(255) NOT NULL,
                       author VARCHAR(255) NOT NULL,
                       available_copies INTEGER NOT NULL DEFAULT 0,
                       total_copies INTEGER NOT NULL DEFAULT 0,

                       CONSTRAINT chk_books_available_copies
                           CHECK (available_copies >= 0),

                       CONSTRAINT chk_books_total_copies
                           CHECK (total_copies >= 0),

                       CONSTRAINT chk_books_copies
                           CHECK (available_copies <= total_copies)
);


-- =========================================
-- TABLE: readers
-- =========================================

CREATE TABLE readers (
                         id SERIAL PRIMARY KEY,
                         name VARCHAR(255) NOT NULL,
                         email VARCHAR(255) UNIQUE
);


-- =========================================
-- TABLE: book_loans
-- =========================================

CREATE TABLE book_loans (
                            id SERIAL PRIMARY KEY,
                            book_id INTEGER NOT NULL REFERENCES books(id),
                            reader_id INTEGER NOT NULL REFERENCES readers(id),
                            loan_date DATE DEFAULT CURRENT_DATE,
                            return_date DATE,
                            status VARCHAR(20) DEFAULT 'BORROWED',

                            CONSTRAINT chk_book_loans_status
                                CHECK (status IN ('BORROWED', 'RETURNED')),

                            CONSTRAINT chk_book_loans_dates
                                CHECK (return_date IS NULL OR return_date >= loan_date)
);


-- =========================================
-- INDEXES
-- =========================================

CREATE INDEX idx_book_loans_status
    ON book_loans(status);

CREATE INDEX idx_book_loans_book_id
    ON book_loans(book_id);

CREATE INDEX idx_book_loans_reader_id
    ON book_loans(reader_id);


-- =========================================
-- TEST DATA
-- =========================================

INSERT INTO books (
    title,
    author,
    available_copies,
    total_copies
)
VALUES
    ('Война и мир', 'Лев Толстой', 3, 3),
    ('Преступление и наказание', 'Фёдор Достоевский', 1, 1),
    ('Мастер и Маргарита', 'Михаил Булгаков', 0, 2);


INSERT INTO readers (name, email)
VALUES
    ('Алексей Иванов', 'ivanov@example.com'),
    ('Мария Петрова', 'petrova@example.com');
