INSERT INTO artist (artist_id, name)
VALUES (-601, 'Lab Six Fixture Artist');

INSERT INTO media_type (media_type_id, name)
VALUES (-601, 'Lab Six Fixture Audio');

INSERT INTO album (album_id, title, artist_id)
VALUES
    (-602, 'Fixture Album A', -601),
    (-601, 'Fixture Album B', -601);

INSERT INTO track (track_id, name, album_id, media_type_id, milliseconds, unit_price)
VALUES
    (-602, 'Fixture Track One', -602, -601, 120000, 0.99),
    (-601, 'Fixture Track Two', -602, -601, 180000, 0.99);
