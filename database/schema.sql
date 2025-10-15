CREATE DATABASE IF NOT EXISTS library_management
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;

USE library_management;

CREATE TABLE authors (
                         id_author INT PRIMARY KEY AUTO_INCREMENT,
                         full_name VARCHAR(150) NOT NULL,
                         birth_year INT,
                         country VARCHAR(50),
                         biography TEXT,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE books (
                       id_book INT PRIMARY KEY AUTO_INCREMENT,
                       title VARCHAR(200) NOT NULL,
                       author VARCHAR(150) NOT NULL,
                       isbn VARCHAR(20) UNIQUE,
                       publisher VARCHAR(100),
                       year_published INT,
                       genre VARCHAR(50),
                       pages INT,
                       language VARCHAR(30) DEFAULT 'Українська',
                       total_copies INT NOT NULL DEFAULT 1,
                       available_copies INT NOT NULL DEFAULT 1,
                       description TEXT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       CONSTRAINT chk_copies CHECK (available_copies >= 0 AND available_copies <= total_copies)
) ENGINE=InnoDB;

CREATE TABLE readers (
                         id_reader INT PRIMARY KEY AUTO_INCREMENT,
                         last_name VARCHAR(100) NOT NULL,
                         first_name VARCHAR(100) NOT NULL,
                         middle_name VARCHAR(100),
                         birth_date DATE,
                         address VARCHAR(250),
                         phone VARCHAR(15),
                         email VARCHAR(100) UNIQUE,
                         registration_date DATE NOT NULL DEFAULT (CURRENT_DATE),
                         is_active BOOLEAN DEFAULT TRUE,
                         notes TEXT,
                         created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
) ENGINE=InnoDB;

CREATE TABLE loans (
                       id_loan INT PRIMARY KEY AUTO_INCREMENT,
                       id_book INT NOT NULL,
                       id_reader INT NOT NULL,
                       loan_date DATE NOT NULL DEFAULT (CURRENT_DATE),
                       due_date DATE NOT NULL,
                       return_date DATE,
                       status ENUM('active', 'returned', 'overdue') NOT NULL DEFAULT 'active',
                       fine_amount DECIMAL(10, 2) DEFAULT 0.00,
                       notes TEXT,
                       created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                       updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                       FOREIGN KEY (id_book) REFERENCES books(id_book) ON DELETE CASCADE ON UPDATE CASCADE,
                       FOREIGN KEY (id_reader) REFERENCES readers(id_reader) ON DELETE CASCADE ON UPDATE CASCADE,
                       CONSTRAINT chk_dates CHECK (due_date >= loan_date)
) ENGINE=InnoDB;

CREATE TABLE book_authors (
                              id_book INT NOT NULL,
                              id_author INT NOT NULL,
                              PRIMARY KEY (id_book, id_author),
                              FOREIGN KEY (id_book) REFERENCES books(id_book) ON DELETE CASCADE,
                              FOREIGN KEY (id_author) REFERENCES authors(id_author) ON DELETE CASCADE
) ENGINE=InnoDB;