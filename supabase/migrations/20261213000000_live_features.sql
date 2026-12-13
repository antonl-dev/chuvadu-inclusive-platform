-- Live offerings, likes update, avatar uploads, and post comments

create policy "Public insert offerings"
  on offerings for insert
  with check (true);

create policy "Public update showcase_posts"
  on showcase_posts for update
  using (true);

create policy "Public upload avatars"
  on storage.objects for insert
  with check (bucket_id = 'avatars');

create policy "Public update avatars"
  on storage.objects for update
  using (bucket_id = 'avatars');

create table if not exists post_comments (
  id uuid primary key default gen_random_uuid(),
  post_id uuid references showcase_posts(id) on delete cascade,
  author_name text not null,
  body text not null,
  created_at timestamptz default now()
);

alter table post_comments enable row level security;

create policy "Public read post_comments"
  on post_comments for select
  using (true);

create policy "Public insert post_comments"
  on post_comments for insert
  with check (true);
