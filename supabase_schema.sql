-- ============================================================================
-- Mirax Studio — Free Supabase Online Publishing Schema
-- Paste this entire script into: Supabase Dashboard -> SQL Editor -> Run
-- ============================================================================

-- 1. Published Novels Table
create table if not exists public.published_novels (
    id text primary key,
    author_id uuid not null references auth.users(id) on delete cascade,
    author_name text not null default 'كاتب ميراكس',
    title text not null,
    subtitle text not null default '',
    genre text not null default 'خيال علمي',
    synopsis text not null default '',
    status text not null default 'قيد الكتابة',
    cover_url text,
    cover_preset_id text not null default 'midnight_gold',
    cover_is_3d boolean not null default false,
    chapters_count int not null default 0,
    total_words int not null default 0,
    views_count int not null default 0,
    likes_count int not null default 0,
    created_at timestamptz not null default now(),
    updated_at timestamptz not null default now()
);

-- 2. Published Chapters Table
create table if not exists public.published_chapters (
    id text primary key,
    novel_id text not null references public.published_novels(id) on delete cascade,
    author_id uuid not null references auth.users(id) on delete cascade,
    title text not null,
    summary text not null default '',
    content text not null default '',
    order_index int not null default 0,
    word_count int not null default 0,
    updated_at timestamptz not null default now()
);

-- 3. Reader Comments Table
create table if not exists public.published_comments (
    id uuid primary key default gen_random_uuid(),
    novel_id text not null references public.published_novels(id) on delete cascade,
    user_id uuid not null references auth.users(id) on delete cascade,
    author_name text not null default 'قارئ',
    body text not null,
    created_at timestamptz not null default now()
);

-- 4. Enable Row Level Security (RLS)
alter table public.published_novels enable row level security;
alter table public.published_chapters enable row level security;
alter table public.published_comments enable row level security;

-- Public Read Policies (Guests & Readers can read all published works)
drop policy if exists "Public read novels" on public.published_novels;
create policy "Public read novels" on public.published_novels
    for select using (true);

drop policy if exists "Public read chapters" on public.published_chapters;
create policy "Public read chapters" on public.published_chapters
    for select using (true);

drop policy if exists "Public read comments" on public.published_comments;
create policy "Public read comments" on public.published_comments
    for select using (true);

-- Author Write Policies (Only the authenticated owner can publish/edit/delete their work)
drop policy if exists "Author insert own novels" on public.published_novels;
create policy "Author insert own novels" on public.published_novels
    for insert with check (auth.uid() = author_id);

drop policy if exists "Author update own novels" on public.published_novels;
create policy "Author update own novels" on public.published_novels
    for update using (auth.uid() = author_id);

drop policy if exists "Author delete own novels" on public.published_novels;
create policy "Author delete own novels" on public.published_novels
    for delete using (auth.uid() = author_id);

drop policy if exists "Author manage own chapters" on public.published_chapters;
create policy "Author manage own chapters" on public.published_chapters
    for all using (auth.uid() = author_id) with check (auth.uid() = author_id);

drop policy if exists "Signed-in users insert comments" on public.published_comments;
create policy "Signed-in users insert comments" on public.published_comments
    for insert with check (auth.uid() = user_id);

drop policy if exists "Users delete own comments" on public.published_comments;
create policy "Users delete own comments" on public.published_comments
    for delete using (auth.uid() = user_id);

-- 5. Safe Atomic RPC Functions for Views & Likes (Works for all readers)
create or replace function public.increment_novel_views(target_novel_id text)
returns void language sql security definer as $$
    update public.published_novels
    set views_count = views_count + 1
    where id = target_novel_id;
$$;

create or replace function public.increment_novel_likes(target_novel_id text)
returns void language sql security definer as $$
    update public.published_novels
    set likes_count = likes_count + 1
    where id = target_novel_id;
$$;

-- 6. Public Cover Images Storage Bucket
insert into storage.buckets (id, name, public)
values ('covers', 'covers', true)
on conflict (id) do nothing;

drop policy if exists "Public read covers" on storage.objects;
create policy "Public read covers" on storage.objects
    for select using (bucket_id = 'covers');

drop policy if exists "Authenticated upload covers" on storage.objects;
create policy "Authenticated upload covers" on storage.objects
    for insert with check (bucket_id = 'covers' and auth.role() = 'authenticated');

drop policy if exists "Authenticated update covers" on storage.objects;
create policy "Authenticated update covers" on storage.objects
    for update using (bucket_id = 'covers' and auth.role() = 'authenticated');
