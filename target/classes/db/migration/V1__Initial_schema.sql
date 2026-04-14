CREATE TABLE authors (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    biography VARCHAR(500),
    birth_date DATE,
    nationality VARCHAR(50)
);

CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(200)
);

CREATE TABLE books (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    title VARCHAR(200) NOT NULL,
    isbn VARCHAR(13) NOT NULL UNIQUE,
    description VARCHAR(1000),
    publication_date DATE,
    price DECIMAL(10,2),
    total_copies INT NOT NULL DEFAULT 0,
    available_copies INT NOT NULL DEFAULT 0,
    status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    author_id BIGINT,
    category_id BIGINT,
    FOREIGN KEY (author_id) REFERENCES authors(id),
    FOREIGN KEY (category_id) REFERENCES categories(id)
);

INSERT INTO categories (code, name, description) VALUES
('FIC', 'Fiction', 'Fictional literature and novels'),
('SCI', 'Science', 'Scientific books and publications'),
('TECH', 'Technology', 'Technology and computer science'),
('HIST', 'History', 'Historical books and references'),
('ART', 'Art', 'Arts and creative works');

INSERT INTO authors (name, biography, nationality) VALUES
('J.K. Rowling', 'British author best known for Harry Potter series', 'British'),
('George Orwell', 'English novelist and essayist', 'British'),
('Martin Fowler', 'Software development author and speaker', 'British');

INSERT INTO books (title, isbn, description, total_copies, available_copies, author_id, category_id) VALUES
('Harry Potter and the Philosopher''s Stone', '9780747532743', 'First book in Harry Potter series', 5, 5, 1, 1),
('1984', '9780451524935', 'Dystopian social science fiction novel', 3, 3, 2, 1),
('Refactoring', '9780201485677', 'Improving the design of existing code', 2, 2, 3, 4);
