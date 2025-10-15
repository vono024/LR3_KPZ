USE library_management;

DELIMITER //

CREATE TRIGGER after_loan_insert
    AFTER INSERT ON loans
    FOR EACH ROW
BEGIN
    IF NEW.status = 'active' THEN
    UPDATE books
    SET available_copies = available_copies - 1
    WHERE id_book = NEW.id_book;
END IF;
END//

CREATE TRIGGER after_loan_update
    AFTER UPDATE ON loans
    FOR EACH ROW
BEGIN
    IF OLD.status = 'active' AND NEW.status = 'returned' THEN
    UPDATE books
    SET available_copies = available_copies + 1
    WHERE id_book = NEW.id_book;
END IF;
END//

CREATE EVENT update_overdue_loans
ON SCHEDULE EVERY 1 DAY
DO
UPDATE loans
SET status = 'overdue'
WHERE status = 'active' AND due_date < CURDATE()//

                                       DELIMITER ;