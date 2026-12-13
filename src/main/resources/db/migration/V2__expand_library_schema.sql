-- =====================================================
-- V2: Расширение структуры библиотеки
-- Существующие данные сохраняются
-- =====================================================


-- =====================================================
-- 1. BOOKS
-- =====================================================

ALTER TABLE books
    ADD COLUMN IF NOT EXISTS isbn VARCHAR(20);

ALTER TABLE books
    ADD COLUMN IF NOT EXISTS genre VARCHAR(50)
    NOT NULL DEFAULT 'FICTION';

ALTER TABLE books
    ADD COLUMN IF NOT EXISTS publication_year INTEGER
    NOT NULL DEFAULT 0;

ALTER TABLE books
    ADD COLUMN IF NOT EXISTS description TEXT;


-- Заполняем ISBN для уже существующих книг.
-- Используем технические значения, поскольку настоящие
-- ISBN старых книг в БД отсутствуют.

UPDATE books
SET isbn = 'LEGACY-' || LPAD(id::TEXT, 10, '0')
WHERE isbn IS NULL;


ALTER TABLE books
    ALTER COLUMN isbn SET NOT NULL;

ALTER TABLE books
    ALTER COLUMN isbn SET DEFAULT NULL;


-- Ограничения для новых данных

ALTER TABLE books
    ADD CONSTRAINT uq_books_isbn UNIQUE (isbn);

ALTER TABLE books
    ADD CONSTRAINT chk_books_genre
        CHECK (
            genre IN (
                      'FICTION',
                      'SCIENCE',
                      'HISTORY',
                      'BIOGRAPHY',
                      'FANTASY',
                      'MYSTERY',
                      'ROMANCE',
                      'TECHNOLOGY'
                )
            );


-- =====================================================
-- 2. BOOK_LOANS
-- =====================================================

ALTER TABLE book_loans
    ADD COLUMN IF NOT EXISTS due_date DATE;

-- Для старых выдач устанавливаем срок в 14 дней.
-- Даже если книга уже возвращена, исторический срок
-- остаётся зафиксированным.

UPDATE book_loans
SET due_date = loan_date + 14
WHERE due_date IS NULL;


ALTER TABLE book_loans
    ALTER COLUMN due_date SET NOT NULL;

ALTER TABLE book_loans
    ALTER COLUMN due_date
        SET DEFAULT (CURRENT_DATE + 14);


-- =====================================================
-- 3. FULL-TEXT SEARCH
-- =====================================================

ALTER TABLE books
    ADD COLUMN IF NOT EXISTS search_vector TSVECTOR
    GENERATED ALWAYS AS (
    SETWEIGHT(
    TO_TSVECTOR(
    'russian',
    COALESCE(title, '') || ' ' ||
    COALESCE(author, '')
    ),
    'A'
    )
    ||
    SETWEIGHT(
    TO_TSVECTOR(
    'russian',
    COALESCE(description, '')
    ),
    'B'
    )
    ) STORED;


CREATE INDEX IF NOT EXISTS idx_books_search_vector
    ON books USING GIN (search_vector);


-- =====================================================
-- 4. PERFORMANCE INDEXES
-- =====================================================

CREATE INDEX IF NOT EXISTS idx_books_author
    ON books(author);

CREATE INDEX IF NOT EXISTS idx_books_genre
    ON books(genre);

CREATE INDEX IF NOT EXISTS idx_books_title
    ON books(title);

CREATE INDEX IF NOT EXISTS idx_book_loans_due_date
    ON book_loans(due_date)
    WHERE status = 'BORROWED';

CREATE INDEX IF NOT EXISTS idx_book_loans_loan_date
    ON book_loans(loan_date);

CREATE INDEX IF NOT EXISTS idx_book_loans_status_due_date
    ON book_loans(status, due_date);


-- =====================================================
-- 5. VERIFICATION
-- =====================================================

SELECT
    id,
    isbn,
    title,
    author,
    genre,
    publication_year,
    available_copies,
    total_copies
FROM books
ORDER BY id;


SELECT
    id,
    book_id,
    reader_id,
    loan_date,
    due_date,
    return_date,
    status
FROM book_loans
ORDER BY id;
