-- ============================================================
-- 社区功能 Supabase 数据库表结构
-- 仅需在社区功能中使用，不影响本地医案数据
-- 请在 Supabase SQL Editor 中执行
-- ============================================================

-- 帖子表
CREATE TABLE IF NOT EXISTS community_posts (
    id BIGSERIAL PRIMARY KEY,
    title TEXT NOT NULL,
    content TEXT NOT NULL,
    category TEXT NOT NULL DEFAULT '',
    sub_category TEXT NOT NULL DEFAULT '',
    custom_tags TEXT NOT NULL DEFAULT '',
    author_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    author_email TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

-- 评论表
CREATE TABLE IF NOT EXISTS community_comments (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES community_posts(id) ON DELETE CASCADE,
    content TEXT NOT NULL,
    author_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    author_email TEXT NOT NULL DEFAULT '',
    created_at TIMESTAMPTZ DEFAULT NOW()
);

-- 收藏表
CREATE TABLE IF NOT EXISTS community_favorites (
    id BIGSERIAL PRIMARY KEY,
    post_id BIGINT NOT NULL REFERENCES community_posts(id) ON DELETE CASCADE,
    user_id UUID NOT NULL REFERENCES auth.users(id) ON DELETE CASCADE,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    UNIQUE(post_id, user_id)
);

-- 创建索引
CREATE INDEX IF NOT EXISTS idx_posts_category ON community_posts(category);
CREATE INDEX IF NOT EXISTS idx_posts_sub_category ON community_posts(sub_category);
CREATE INDEX IF NOT EXISTS idx_posts_author ON community_posts(author_id);
CREATE INDEX IF NOT EXISTS idx_posts_created ON community_posts(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_comments_post ON community_comments(post_id);
CREATE INDEX IF NOT EXISTS idx_favorites_user ON community_favorites(user_id);
CREATE INDEX IF NOT EXISTS idx_favorites_post ON community_favorites(post_id);

-- 行级安全策略 (RLS)
ALTER TABLE community_posts ENABLE ROW LEVEL SECURITY;
ALTER TABLE community_comments ENABLE ROW LEVEL SECURITY;
ALTER TABLE community_favorites ENABLE ROW LEVEL SECURITY;

-- 帖子表策略：所有人可读，仅作者可改
CREATE POLICY "posts_select_all" ON community_posts FOR SELECT USING (true);
CREATE POLICY "posts_insert_own" ON community_posts FOR INSERT WITH CHECK (auth.uid() = author_id);
CREATE POLICY "posts_update_own" ON community_posts FOR UPDATE USING (auth.uid() = author_id);

-- 评论表策略：所有人可读，仅作者可删改
CREATE POLICY "comments_select_all" ON community_comments FOR SELECT USING (true);
CREATE POLICY "comments_insert_own" ON community_comments FOR INSERT WITH CHECK (auth.uid() = author_id);
CREATE POLICY "comments_delete_own" ON community_comments FOR DELETE USING (auth.uid() = author_id);

-- 收藏表策略：仅自己可见自己的收藏
CREATE POLICY "favorites_select_own" ON community_favorites FOR SELECT USING (auth.uid() = user_id);
CREATE POLICY "favorites_insert_own" ON community_favorites FOR INSERT WITH CHECK (auth.uid() = user_id);
CREATE POLICY "favorites_delete_own" ON community_favorites FOR DELETE USING (auth.uid() = user_id);

-- 更新触发器：自动更新 updated_at
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = NOW();
    RETURN NEW;
END;
$$ language 'plpgsql';

DROP TRIGGER IF EXISTS update_posts_updated_at ON community_posts;
CREATE TRIGGER update_posts_updated_at
    BEFORE UPDATE ON community_posts
    FOR EACH ROW
    EXECUTE FUNCTION update_updated_at_column();
