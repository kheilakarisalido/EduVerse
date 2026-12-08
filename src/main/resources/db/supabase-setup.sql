-- EduVerse: Admin, Achievements, Reports & Settings setup for Supabase.
--
-- Run this ONCE in Supabase Dashboard -> SQL Editor, AFTER starting the Spring Boot
-- backend at least once (ddl-auto=update creates the new tables and columns).
-- It is safe to run more than once. Spring Boot does not run this file automatically.

-- 1. Hibernate never widens existing columns. Icons and descriptions can be long
--    (uploaded images are stored as data: URLs), so make them text.
alter table achievement alter column icon type text;
alter table achievement alter column description type text;

-- 2. Seed the starter achievements shown on the Achievements page.
--    criteria_type is one of: NONE, QUESTS_CREATED, MILESTONES_COMPLETED,
--    STUDY_GROUPS_JOINED, FOCUS_SESSIONS, STREAK_DAYS, LEVEL_REACHED
insert into achievement (achievement_name, description, icon, xp_reward, reward_coins, criteria_type, criteria_threshold, created_at)
select v.name, v.description, v.icon, v.xp, 0, v.criteria, v.threshold, now()
from (values
    ('Rite of the Hourglass', 'Complete 4 Pomodoro focus sessions.',             '/Award1.png'     , 150, 'FOCUS_SESSIONS',      4),
    ('First Chapter',         'Create your first quest in the Quest Journal.',   '/Award1.png'     , 100, 'QUESTS_CREATED',      1),
    ('Study Circle',          'Join your first study group.',                    '/Award1.png'     ,  50, 'STUDY_GROUPS_JOINED', 1),
    ('Week of Wonders',       'Keep a 7 day study streak.',                      '/Award1.png'     , 200, 'STREAK_DAYS',         7)
) as v(name, description, icon, xp, criteria, threshold)
where not exists (select 1 from achievement a where a.achievement_name = v.name);

-- 3. Give achievements created before this change sensible defaults.
update achievement set xp_reward = 0 where xp_reward is null;
update achievement set criteria_type = 'NONE', criteria_threshold = 0 where criteria_type is null;

-- 4. Make an existing account an administrator (replace the email, then run).
--    Admin-only pages: Reports, achievement create/delete, /api/admins.
-- update users set role = 'ADMINISTRATOR' where lower(email) = lower('your.email@cit.edu');

-- 5. Security: the browser never talks to these tables directly (it goes through
--    Spring Boot), so turn on Row Level Security with no policies. This blocks
--    Supabase's public REST API (anon key) from reading them, while the backend's
--    database connection keeps full access.
alter table achievement         enable row level security;
alter table student_achievement enable row level security;
alter table focus_session       enable row level security;
alter table user_activity       enable row level security;
alter table user_settings       enable row level security;
alter table admin               enable row level security;
alter table focus_goal          enable row level security;
