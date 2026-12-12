-- Allow deleting showcase posts
create policy "Public delete showcase_posts"
  on showcase_posts for delete
  using (true);
