TRUNCATE TABLE crowdfunding.supporting, crowdfunding.sponsors, crowdfunding.milestones, crowdfunding.rewards, crowdfunding.authors, crowdfunding.projects;

INSERT INTO crowdfunding.authors (first_name, last_name, patronymic, description, bank_account) VALUES 
	('Иван', 'Иванов', 'Иванович', 'опсиание Ивана ИИ', 'банковсая информация Ивана ИИ'),
	('Неиван', 'Неиванов', 'Неиванович', 'описание Неивана НН', 'банковская информация Неивана НН'),
	('Дмитрий', 'Старцев', 'Алексеевич', 'описание Димы СА', 'б. и. Димы СА'),
	('Стас', 'Стасов', 'Стасович', 'описание Стаса СС', 'банковская информация Стаса СС'),
	('Перри', 'Утконос', '', 'описание Перри Утконоса', 'банковская информация Перри Утконоса');
	
INSERT INTO crowdfunding.projects (name, target_sum, collected_sum, description, date_creation, date_closing, business_plan, status, author_id) VALUES
	('Тест проект', 10000, 0, 'описание тестового проекта', CURRENT_DATE, '2030-01-01', 'здесь бизнес план', 'collecting', 1),
	('Тест проект димы', 1000, 500, 'описание тестового проекта димы', CURRENT_DATE, '2027-01-01', 'здесь бизнес план', 'collecting', 3),
	('Тест проект утконоса', 1337000, 0, 'описание тестового проекта утконоса', CURRENT_DATE, '2031-01-01', 'здесь бизнес план', 'collecting', 5);
	
INSERT INTO crowdfunding.sponsors (nickname, bank_account) VALUES
	('Спонсор_1', 'банковская информация спонсора 1'),
	('DIMAS', 'банковская информация спонсора DIMAS'),
	('NIKITOS', 'банковская информация спонсора NIKITOS'),
	('SAVELIY', 'банковская информация спонсора SAVELIY'),
	('PERRY_PLATOPUS', 'банковская информация спонсора PERRY PLATUPUS');
	
INSERT INTO crowdfunding.rewards (project_id, MIN_VALUE, MAX_VALUE, reward) VALUES
	(3, 0, 100, 'пример награды при 0-100 у.е.'),
	(3, 100, 1000, 'пример награды при 100-1000 у.е.'),
	(3, 1000, 1050, 'пример награды при 1000-1050 у.е.');
	
INSERT INTO CROWDFUNDING.MILESTONES (name, number, project_id, DESCRIPTION, metrics, START_DATE, end_date, SPENDING_STATS, finished) VALUES 
	('первый этап для тест проекта', 1, 3, 'опсиание 1 этапа тест проекта', 'метрики тест проекта 1 этап', CURRENT_DATE, '2030-01-01', 'статистика трат 1 этапа тест проекта', false),
	('второй этап для тест проекта', 2, 3, 'опсиание 2 этапа тест проекта', 'метрики тест проекта 2 этап', '2030-01-01', '2031-01-01', 'статистика трат 2 этапа тест проекта', false),
	('третий этап для тест проекта', 3, 3, 'опсиание 3 этапа тест проекта', 'метрики тест проекта 3 этап', '2031-01-01', '2032-01-01', 'статистика трат 3 этапа тест проекта', false);
	
INSERT INTO CROWDFUNDING.SUPPORTING (sponsor_id, project_id, amount) VALUES 
	(1, 1, 100),
	(1, 2, 1000),
	(3, 1, 1);