-- Structured Order / Booking Requests between Customers and Creators

create table if not exists orders (
  id uuid primary key default gen_random_uuid(),
  buyer_id uuid references profiles(id) on delete cascade,
  seller_id uuid references profiles(id) on delete cascade,
  offering_title text not null,
  price_label text not null,
  notes text default '',
  status text not null default 'Pending' check (status in ('Pending', 'Accepted', 'Completed')),
  created_at timestamptz default now()
);

alter table orders enable row level security;

create policy "Public read orders"
  on orders for select
  using (true);

create policy "Public insert orders"
  on orders for insert
  with check (true);

create policy "Public update orders"
  on orders for update
  using (true);
