-- Allow authenticated creators (and prototype clients) to upsert their profile,
-- insert showcase posts, and upload MP4s to the showcase-videos bucket.

create policy "Public insert profiles"
  on profiles for insert
  with check (true);

create policy "Public update profiles"
  on profiles for update
  using (true);

create policy "Public insert showcase_posts"
  on showcase_posts for insert
  with check (true);

create policy "Public upload showcase_videos"
  on storage.objects for insert
  with check (bucket_id = 'showcase-videos');

create policy "Public read showcase_videos"
  on storage.objects for select
  using (bucket_id = 'showcase-videos');
