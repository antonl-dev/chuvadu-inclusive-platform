-- Allow creators to publish new workshops
create policy "Public insert workshops"
  on workshops for insert
  with check (true);
