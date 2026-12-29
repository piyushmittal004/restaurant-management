-- Staff saved before departments existed keep a null department until they are edited.
alter table staff
	add column department varchar(120);
