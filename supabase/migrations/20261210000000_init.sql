-- Chuvadu Supabase Schema (Postgres + Storage)
-- Run this in Supabase SQL Editor when connecting Phase 2 backend.

create table if not exists profiles (
  id uuid primary key default gen_random_uuid(),
  name text not null,
  handle text unique not null,
  role text not null,
  location text not null,
  bio text not null,
  skills text[] default '{}',
  accessibility_tags text[] default '{}',
  avatar_url text,
  created_at timestamptz default now()
);

create table if not exists offerings (
  id uuid primary key default gen_random_uuid(),
  creator_id uuid references profiles(id) on delete cascade,
  title text not null,
  offering_type text not null check (offering_type in ('Product', 'Service')),
  price_label text not null,
  description text not null,
  created_at timestamptz default now()
);

create table if not exists showcase_posts (
  id uuid primary key default gen_random_uuid(),
  creator_id uuid references profiles(id) on delete cascade,
  title text not null,
  caption text not null,
  category_tag text not null,
  audio_description text not null,
  video_url text not null,
  likes_count int default 0,
  created_at timestamptz default now()
);

create table if not exists workshops (
  id uuid primary key default gen_random_uuid(),
  creator_id uuid references profiles(id) on delete set null,
  title text not null,
  host_name text not null,
  date_label text not null,
  format text not null,
  summary text not null,
  is_free boolean default true,
  registration_url text,
  created_at timestamptz default now()
);

create table if not exists messages (
  id uuid primary key default gen_random_uuid(),
  sender_id uuid references profiles(id) on delete cascade,
  recipient_id uuid references profiles(id) on delete cascade,
  body text not null,
  created_at timestamptz default now()
);

-- Public storage bucket for compressed short MP4 showcase clips
insert into storage.buckets (id, name, public)
values ('showcase-videos', 'showcase-videos', true)
on conflict (id) do nothing;

-- Public storage bucket for creator profile avatars
insert into storage.buckets (id, name, public)
values ('avatars', 'avatars', true)
on conflict (id) do nothing;

-- Enable Row Level Security with public read access for prototype
alter table profiles enable row level security;
alter table offerings enable row level security;
alter table showcase_posts enable row level security;
alter table workshops enable row level security;
alter table messages enable row level security;

create policy "Public read profiles" on profiles for select using (true);
create policy "Public read offerings" on offerings for select using (true);
create policy "Public read showcase_posts" on showcase_posts for select using (true);
create policy "Public read workshops" on workshops for select using (true);
create policy "Public read messages" on messages for select using (true);
create policy "Public insert messages" on messages for insert with check (true);
