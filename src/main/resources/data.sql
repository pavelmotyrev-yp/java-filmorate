MERGE INTO mpa (id, name) KEY (id) VALUES (1, 'G');
MERGE INTO mpa (id, name) KEY (id) VALUES (2, 'PG');
MERGE INTO mpa (id, name) KEY (id) VALUES (3, 'PG-13');
MERGE INTO mpa (id, name) KEY (id) VALUES (4, 'R');
MERGE INTO mpa (id, name) KEY (id) VALUES (5, 'NC-17');

MERGE INTO genre (id, name) KEY (id) VALUES (1, 'Comedy');
MERGE INTO genre (id, name) KEY (id) VALUES (2, 'Drama');
MERGE INTO genre (id, name) KEY (id) VALUES (3, 'Sci-Fi');
MERGE INTO genre (id, name) KEY (id) VALUES (4, 'Thriller');
MERGE INTO genre (id, name) KEY (id) VALUES (5, 'Animation');
MERGE INTO genre (id, name) KEY (id) VALUES (6, 'Action');
