DELETE FROM CROWDFUNDING.AUTHORS 
	WHERE id = 9 
	RETURNING id, first_name, last_name, description
	
DELETE FROM CROWDFUNDING.REWARDS 
	WHERE min_value < 1000000
	RETURNING id, min_value, max_value, reward
	
DELETE FROM CROWDFUNDING.SPONSORS 
	WHERE id = 5
	RETURNING *
	
--SQL Error [23503]: ERROR: update or delete on table "sponsors" violates foreign key constraint "fk_sponsor_id" on table "supporting"
--  Detail: Key (id)=(5) is still referenced from table "supporting".

DELETE FROM CROWDFUNDING.SUPPORTING 
	WHERE sponsor_id = 5
	RETURNING *
	
DELETE FROM CROWDFUNDING.SPONSORS
	WHERE id = 5
	RETURNING *
	
TRUNCATE TABLE crowdfunding.sponsors RESTART IDENTITY CASCADE

INSERT INTO crowdfunding.sponsors (nickname, bank_account) VALUES
	('новый спонсор', 'банковская информация нового спонсора')

