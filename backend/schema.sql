-- Enable UUID Extension
create extension if not exists "uuid-ossp";

-- Create photos storage bucket in Supabase Storage
insert into storage.buckets (id, name, public)
values ('photos', 'photos', true)
on conflict (id) do nothing;

-- Allow public access to read photos from bucket
create policy "Public Access Read"
  on storage.objects for select
  using ( bucket_id = 'photos' );

-- Allow uploads to photos bucket
create policy "Public Upload Photos"
  on storage.objects for insert
  with check ( bucket_id = 'photos' );

-- Allow deletion from photos bucket
create policy "Public Delete Photos"
  on storage.objects for delete
  using ( bucket_id = 'photos' );

-- Database table for storing photo records
create table if not exists public.photos (
    id text primary key,
    title text not null default 'Untitled',
    description text default '',
    photo_url text not null,
    album_name text default 'General',
    is_favorite boolean default false,
    file_size bigint default 0,
    created_at timestamp with time zone default timezone('utc'::text, now()) not null
);

-- Enable Row Level Security (RLS)
alter table public.photos enable row level security;

create policy "Allow all select"
  on public.photos for select
  using ( true );

create policy "Allow all insert"
  on public.photos for insert
  with check ( true );

create policy "Allow all update"
  on public.photos for update
  using ( true );

create policy "Allow all delete"
  on public.photos for delete
  using ( true );
