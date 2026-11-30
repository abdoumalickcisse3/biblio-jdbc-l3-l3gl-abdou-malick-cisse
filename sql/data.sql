INSERT INTO category (label) VALUES
('Informatique'), ('Mathematiques'), ('Litterature'), ('Histoire'), ('Sciences economiques');

INSERT INTO author (last_name, first_name, nationality) VALUES
('Diop',    'Birago',    'Senegalaise'),
('Sembene', 'Ousmane',   'Senegalaise'),
('Ba',      'Mariama',   'Senegalaise'),
('Bloch',   'Joshua',    'Americaine'),
('Gamma',   'Erich',     'Suisse'),
('Knuth',   'Donald',    'Americaine'),
('Cormen',  'Thomas',    'Americaine'),
('Hugo',    'Victor',    'Francaise'),
('Kourouma','Ahmadou',   'Ivoirienne'),
('Piketty', 'Thomas',    'Francaise');

INSERT INTO book (isbn, title, publication_year, publisher, page_count, total_copies, available_copies, category_id, author_id) VALUES
('978-0134685991','Effective Java',2018,'Addison-Wesley',412,5,5,1,4),
('978-0201633610','Design Patterns',1994,'Addison-Wesley',395,3,3,1,5),
('978-0262033848','Introduction to Algorithms',2009,'MIT Press',1312,4,4,1,7),
('978-0201896831','The Art of Computer Programming',1997,'Addison-Wesley',650,2,2,1,6),
('978-2070360024','Les Contes d Amadou Koumba',1947,'Presence Africaine',180,6,6,3,1),
('978-2708704404','Les Bouts de bois de Dieu',1960,'Presence Africaine',380,4,4,3,2),
('978-2708705395','Une si longue lettre',1979,'NEA',130,8,8,3,3),
('978-2070409228','Les Miserables',1862,'Gallimard',1500,3,3,3,8),
('978-2020231299','Allah n est pas oblige',2000,'Seuil',230,5,5,3,9),
('978-2021082289','Le Capital au XXIe siecle',2013,'Seuil',970,3,3,5,10),
('978-0134685001','Java Concurrency',2006,'Addison-Wesley',380,2,2,1,4),
('978-0201633611','Refactoring',1999,'Addison-Wesley',430,3,3,1,5),
('978-0262033849','Algorithms Unlocked',2013,'MIT Press',240,4,4,1,7),
('978-0201896832','Concrete Mathematics',1994,'Addison-Wesley',657,2,2,2,6),
('978-2070360025','Contes et Lavanes',1963,'Presence Africaine',200,3,3,3,1),
('978-2708704405','Le Docker noir',1956,'Debresse',220,2,2,3,2),
('978-2708705396','Un chant ecarlate',1981,'NEA',250,4,4,3,3),
('978-2070409229','Notre-Dame de Paris',1831,'Gallimard',940,3,3,3,8),
('978-2020231300','En attendant le vote',1998,'Seuil',360,3,3,4,9),
('978-2021082290','Le Capital et l ideologie',2019,'Seuil',1200,2,2,5,10),
('978-0134685002','Clean Code',2008,'Prentice Hall',464,6,6,1,4),
('978-0201633612','Patterns of Enterprise',2002,'Addison-Wesley',560,2,2,1,5),
('978-0262033850','Algorithms Illuminated',2017,'MIT Press',220,3,3,1,7),
('978-0201896833','Surreal Numbers',1974,'Addison-Wesley',119,2,2,2,6),
('978-2070360026','La Plume raboutee',1978,'Presence Africaine',160,2,2,3,1),
('978-2708704406','Xala',1973,'Presence Africaine',170,5,5,3,2),
('978-2708705397','Le Vieux Negre et la medaille',1956,'NEA',190,3,3,4,3),
('978-2070409230','Quatrevingt-treize',1874,'Gallimard',500,2,2,4,8),
('978-2020231301','Les Soleils des independances',1968,'Seuil',200,4,4,3,9),
('978-2021082291','L Economie des inegalites',1997,'La Decouverte',120,3,3,5,10);

INSERT INTO student (student_number, last_name, first_name, email, program, level) VALUES
('L3GL001','Cisse','Abdou Malick','abdou.cisse@isi.sn','Genie Logiciel','L3'),
('L3GL002','Diop','Fatou','fatou.diop@isi.sn','Genie Logiciel','L3'),
('L3GL003','Ndiaye','Moussa','moussa.ndiaye@isi.sn','Genie Logiciel','L3'),
('L3GL004','Fall','Awa','awa.fall@isi.sn','Genie Logiciel','L3'),
('L3GL005','Sow','Ibrahima','ibrahima.sow@isi.sn','Genie Logiciel','L3'),
('L2GL006','Gueye','Khadija','khadija.gueye@isi.sn','Genie Logiciel','L2'),
('L2GL007','Sarr','Omar','omar.sarr@isi.sn','Genie Logiciel','L2'),
('L2RT008','Ba','Aminata','aminata.ba@isi.sn','Reseaux','L2'),
('L1GL009','Diallo','Cheikh','cheikh.diallo@isi.sn','Genie Logiciel','L1'),
('L1GL010','Toure','Mariama','mariama.toure@isi.sn','Genie Logiciel','L1'),
('M1GL011','Seck','Alioune','alioune.seck@isi.sn','Genie Logiciel','M1'),
('M1GL012','Niang','Rokhaya','rokhaya.niang@isi.sn','Genie Logiciel','M1'),
('M2GL013','Thiam','Babacar','babacar.thiam@isi.sn','Genie Logiciel','M2'),
('M2GL014','Mbaye','Astou','astou.mbaye@isi.sn','Genie Logiciel','M2'),
('L3RT015','Kane','Samba','samba.kane@isi.sn','Reseaux','L3');

INSERT INTO loan (student_id, book_id, loan_date, due_date, return_date) VALUES
(1, 1,  CURRENT_DATE - 60, CURRENT_DATE - 46, CURRENT_DATE - 50),
(2, 1,  CURRENT_DATE - 55, CURRENT_DATE - 41, CURRENT_DATE - 45),
(3, 5,  CURRENT_DATE - 50, CURRENT_DATE - 36, CURRENT_DATE - 40),
(4, 7,  CURRENT_DATE - 45, CURRENT_DATE - 31, CURRENT_DATE - 35),
(5, 1,  CURRENT_DATE - 40, CURRENT_DATE - 26, CURRENT_DATE - 30),
(1, 3,  CURRENT_DATE - 35, CURRENT_DATE - 21, CURRENT_DATE - 25),
(6, 7,  CURRENT_DATE - 30, CURRENT_DATE - 16, CURRENT_DATE - 20),
(7, 21, CURRENT_DATE - 28, CURRENT_DATE - 14, CURRENT_DATE - 18);

INSERT INTO loan (student_id, book_id, loan_date, due_date) VALUES
(1, 21, CURRENT_DATE - 3,  CURRENT_DATE + 11),
(2, 5,  CURRENT_DATE - 5,  CURRENT_DATE + 9),
(3, 7,  CURRENT_DATE - 2,  CURRENT_DATE + 12),
(4, 1,  CURRENT_DATE - 7,  CURRENT_DATE + 7),
(5, 3,  CURRENT_DATE - 1,  CURRENT_DATE + 13),
(8, 26, CURRENT_DATE - 6,  CURRENT_DATE + 8),
(9, 7,  CURRENT_DATE - 4,  CURRENT_DATE + 10),
(11,2,  CURRENT_DATE - 9,  CURRENT_DATE + 5);

INSERT INTO loan (student_id, book_id, loan_date, due_date) VALUES
(12, 21, CURRENT_DATE - 30, CURRENT_DATE - 16),
(13, 5,  CURRENT_DATE - 25, CURRENT_DATE - 11),
(14, 29, CURRENT_DATE - 40, CURRENT_DATE - 26),
(15, 6,  CURRENT_DATE - 20, CURRENT_DATE - 6);

UPDATE book b
SET available_copies = b.total_copies - (
    SELECT COUNT(*) FROM loan l WHERE l.book_id = b.id AND l.return_date IS NULL
);
