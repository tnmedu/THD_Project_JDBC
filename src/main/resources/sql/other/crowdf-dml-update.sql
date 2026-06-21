UPDATE crowdfunding.authors 
	SET DESCRIPTION = 'пример нового описания'
	WHERE ID = 6
	RETURNING id, first_name, last_name, patronymic, description AS new_desc
	
UPDATE crowdfunding.projects
	SET target_sum = TARGET_SUM * 1.50
	WHERE name = 'Тест проект'
	RETURNING id, name, target_sum AS new_target_sum
	
UPDATE CROWDFUNDING.MILESTONES
	SET description = 'новое описание пределанного этапа',
	number = number + 1
	WHERE id = 4
	RETURNING id, number AS new_number, description AS new_description, project_id

SELECT * FROM CROWDFUNDING.REWARDS WHERE project_id = 3
	
UPDATE CROWDFUNDING.REWARDS
	SET min_value = min_value * 10,
	max_value = max_value * 10
	WHERE project_id = 3
	RETURNING id, project_id, min_value AS new_min, max_value AS new_max
	