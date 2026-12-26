-- Run once against an existing database. Existing image_url values are retained
-- because URL text cannot be converted into image bytes by a schema migration.
ALTER TABLE ITEM ADD COLUMN image_data BLOB;
