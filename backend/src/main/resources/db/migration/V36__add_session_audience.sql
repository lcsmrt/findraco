-- A session belongs to one product. The audience keeps a findraco session from renewing a Daruma one and the reverse;
-- every row that exists today is findraco's.

ALTER TABLE user_sessions ADD COLUMN audience varchar(16) NOT NULL DEFAULT 'findraco';

ALTER TABLE user_sessions ADD CONSTRAINT ck_user_sessions_audience CHECK (audience IN ('findraco', 'daruma'));
