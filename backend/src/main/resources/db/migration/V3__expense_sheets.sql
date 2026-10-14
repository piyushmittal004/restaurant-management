create table expense_sheets (
	id bigserial primary key,
	business_date date not null unique,
	status varchar(32) not null,
	uploaded_by bigint references users (id),
	created_at timestamptz not null default now()
);

alter table images
	add column expense_sheet_id bigint references expense_sheets (id);

create table expense_vendor_rows (
	id bigserial primary key,
	expense_sheet_id bigint not null references expense_sheets (id),
	vendor_id bigint references vendors (id),
	raw_vendor_name varchar(160),
	pending numeric(14, 2),
	today_amount numeric(14, 2),
	total numeric(14, 2),
	paid numeric(14, 2),
	balance numeric(14, 2),
	sort_order integer not null
);

create table expense_lines (
	id bigserial primary key,
	expense_sheet_id bigint not null references expense_sheets (id),
	category_name varchar(160),
	rate numeric(14, 2),
	quantity numeric(12, 3),
	amount numeric(14, 2),
	staff varchar(120),
	advance numeric(14, 2),
	sort_order integer not null
);
