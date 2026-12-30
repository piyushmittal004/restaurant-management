-- Money given to a staff member ahead of salary. It is deducted from the month of given_on.
create table salary_advances (
	id bigserial primary key,
	staff_id bigint not null references staff (id) on delete cascade,
	given_on date not null,
	amount numeric(14, 2) not null check (amount > 0),
	note varchar(200),
	recorded_by bigint references users (id),
	created_at timestamptz not null default now()
);

create index salary_advances_given_on_idx on salary_advances (given_on);
