USE library_management;

CREATE INDEX idx_author_name ON authors(full_name);
CREATE INDEX idx_book_title ON books(title);
CREATE INDEX idx_book_author ON books(author);
CREATE INDEX idx_book_isbn ON books(isbn);
CREATE INDEX idx_book_genre ON books(genre);
CREATE INDEX idx_reader_name ON readers(last_name, first_name);
CREATE INDEX idx_reader_phone ON readers(phone);
CREATE INDEX idx_reader_email ON readers(email);
CREATE INDEX idx_loan_status ON loans(status);
CREATE INDEX idx_loan_dates ON loans(loan_date, due_date);
CREATE INDEX idx_loan_book ON loans(id_book);
CREATE INDEX idx_loan_reader ON loans(id_reader);