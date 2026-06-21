SELECT * FROM crowdfunding.projects 

SELECT name, target_sum, collected_sum, description FROM crowdfunding.projects 

SELECT * FROM crowdfunding.projects WHERE COLLECTED_SUM <= 0

SELECT * FROM crowdfunding.projects WHERE name = 'Тест проект'

SELECT * FROM crowdfunding.projects WHERE COLLECTED_SUM = 0 AND TARGET_SUM = 10000

SELECT * FROM crowdfunding.projects WHERE COLLECTED_SUM = 0 OR COLLECTED_SUM = 500

SELECT * FROM crowdfunding.authors WHERE PATRONYMIC IS NULL

SELECT * FROM crowdfunding.authors WHERE PATRONYMIC IS NOT NULL LIMIT 3

SELECT target_sum * 1.20 AS target_corrected_price FROM crowdfunding.projects WHERE target_sum > 1000

SELECT CONCAT_WS(' ', first_name, last_name, patronymic) AS full_name FROM crowdfunding.authors