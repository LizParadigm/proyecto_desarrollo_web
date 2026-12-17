-- llenado.sql está en LATIN1 (igual que la BD); así se cargan bien los acentos.
SET client_encoding = 'LATIN1';
\i /scripts/llenado.sql
