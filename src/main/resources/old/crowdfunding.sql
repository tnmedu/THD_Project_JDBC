-- 28 Вариант Краундфандинг

DROP SCHEMA IF EXISTS crowdfunding CASCADE;

CREATE SCHEMA crowdfunding;

DROP TABLE IF EXISTS crowdfunding.projects;
DROP TABLE IF EXISTS crowdfunding.sponsors;
DROP TABLE IF EXISTS crowdfunding.supporting;
DROP TABLE IF EXISTS crowdfunding.milestones;
DROP TABLE IF EXISTS crowdfunding.rewards;
DROP TABLE IF EXISTS crowdfunding.authors;

DROP TYPE IF EXISTS statuses;

CREATE TYPE statuses AS ENUM ('collecting', 'in development', 'finished', 'dead');

CREATE TABLE crowdfunding.authors(
	id 				INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
	first_name		VARCHAR(100) NOT NULL,
	last_name		VARCHAR(100) NOT NULL,
	patronymic		VARCHAR(100),
	description		VARCHAR(1000) NOT NULL,
	bank_account	VARCHAR(1000)
);

CREATE TABLE crowdfunding.projects(
	id 				INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
	name			VARCHAR(100) NOT NULL CONSTRAINT name UNIQUE,
	target_sum 		NUMERIC(10,2) NOT NULL CHECK (target_sum > 0.00),
	collected_sum 	NUMERIC(10,2) NOT NULL DEFAULT 0.00,
	description 	VARCHAR(1000) NOT NULL,
	date_creation 	TIMESTAMP DEFAULT CURRENT_DATE NOT NULL,
	date_closing 	TIMESTAMP NOT NULL CHECK (date_closing > CURRENT_DATE),
	business_plan	VARCHAR(1000) NOT NULL,
	status 			statuses DEFAULT 'collecting',
	author_id		INT NOT NULL,

	CONSTRAINT target_collected_sum_dif CHECK (DATE_CLOSING <= DATE_CLOSING),
	CONSTRAINT fk_author_id FOREIGN KEY (author_id) REFERENCES crowdfunding.authors(id) ON DELETE CASCADE
);


CREATE TABLE crowdfunding.rewards(
	id 				INT GENERATED ALWAYS AS IDENTITY,
	project_id		INT NOT NULL,
	min_value		NUMERIC(10,2) NOT NULL,
	max_value		NUMERIC(10,2) NOT NULL CHECK (max_value > 0.00),
	reward			VARCHAR(255) NOT NULL,

	PRIMARY KEY (id, project_id),
	CONSTRAINT min_max_value_dif CHECK (min_value <= max_value),
	CONSTRAINT fk_project_id FOREIGN KEY (project_id) REFERENCES crowdfunding.projects(id) ON DELETE CASCADE
);

CREATE TABLE crowdfunding.milestones(
	id 				INT GENERATED ALWAYS AS IDENTITY,
	number			INT NOT NULL,
	name 			VARCHAR(100),
	project_id		INT NOT NULL,
	description		VARCHAR(1000),
	metrics			VARCHAR(1000),
	spending_stats	VARCHAR(1000),
	start_date		TIMESTAMP DEFAULT CURRENT_DATE NOT NULL,
	end_date		TIMESTAMP NOT NULL CHECK (end_date > CURRENT_DATE),
	finished		BOOLEAN NOT NULL DEFAULT FALSE,
	
	
	PRIMARY KEY (id, number, project_id),
	CONSTRAINT start_end_date_diff CHECK (start_date <= end_date),
	CONSTRAINT fk_project_id FOREIGN KEY (project_id) REFERENCES crowdfunding.projects(id) ON DELETE CASCADE
);

CREATE TABLE crowdfunding.sponsors(
	id 				INT PRIMARY KEY GENERATED ALWAYS AS IDENTITY,
	nickname		VARCHAR(255) NOT NULL,
	bank_account	VARCHAR(1000) 
);

CREATE TABLE crowdfunding.supporting(
	sponsor_id		INT NOT NULL,
	project_id		INT NOT NULL,
	amount			NUMERIC(10,2) NOT NULL CHECK (amount > 0.00),

	PRIMARY KEY (sponsor_id, project_id),
	CONSTRAINT fk_sponsor_id FOREIGN KEY (sponsor_id) REFERENCES crowdfunding.sponsors(id) ON DELETE RESTRICT,
	CONSTRAINT fk_project_id FOREIGN KEY (project_id) REFERENCES crowdfunding.projects(id) ON DELETE RESTRICT
);

