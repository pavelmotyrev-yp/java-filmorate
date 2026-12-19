MERGE INTO mpas (id, name) KEY (id) VALUES (1, 'G');
MERGE INTO mpas (id, name) KEY (id) VALUES (2, 'PG');
MERGE INTO mpas (id, name) KEY (id) VALUES (3, 'PG-13');
MERGE INTO mpas (id, name) KEY (id) VALUES (4, 'R');
MERGE INTO mpas (id, name) KEY (id) VALUES (5, 'NC-17');

MERGE INTO genres (id, name) KEY (id) VALUES (1, 'Comedy');
MERGE INTO genres (id, name) KEY (id) VALUES (2, 'Drama');
MERGE INTO genres (id, name) KEY (id) VALUES (3, 'Sci-Fi');
MERGE INTO genres (id, name) KEY (id) VALUES (4, 'Thriller');
MERGE INTO genres (id, name) KEY (id) VALUES (5, 'Animation');
MERGE INTO genres (id, name) KEY (id) VALUES (6, 'Action');
