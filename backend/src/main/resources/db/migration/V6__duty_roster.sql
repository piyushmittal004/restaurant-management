create table duty_types (
	id bigserial primary key,
	name varchar(120) not null,
	created_at timestamptz not null default now()
);

create unique index duty_types_name_key on duty_types (lower(name));

-- Working periods of a duty. The gap between two periods is the break.
-- Times are minutes after midnight, so no time zone conversion can shift them.
-- An end time at or before the start time falls on the next day.
create table duty_slots (
	duty_type_id bigint not null references duty_types (id) on delete cascade,
	slot_order integer not null,
	starts_minute integer not null check (starts_minute between 0 and 1439),
	ends_minute integer not null check (ends_minute between 0 and 1439),
	primary key (duty_type_id, slot_order)
);

insert into duty_types (name) values ('Straight'), ('Break duty');

insert into duty_slots (duty_type_id, slot_order, starts_minute, ends_minute)
select id, 0, 840, 0 from duty_types where name = 'Straight';

insert into duty_slots (duty_type_id, slot_order, starts_minute, ends_minute)
select d.id, s.slot_order, s.starts_minute, s.ends_minute
from duty_types d
cross join (values (0, 660, 960), (1, 1140, 0)) as s (slot_order, starts_minute, ends_minute)
where d.name = 'Break duty';

-- Staff saved before duty timings existed keep a null duty until they are edited.
alter table staff
	add column duty_type_id bigint references duty_types (id);
